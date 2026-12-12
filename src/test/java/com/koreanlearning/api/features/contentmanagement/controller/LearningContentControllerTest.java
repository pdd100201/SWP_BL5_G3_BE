package com.koreanlearning.api.features.contentmanagement.controller;

import static org.mockito.Mockito.when;
import static org.mockito.ArgumentMatchers.argThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.koreanlearning.api.platform.security.SecurityConfiguration;
import com.koreanlearning.api.features.administration.controller.ModuleGrantController;
import com.koreanlearning.api.features.administration.dto.ModuleGrants;
import com.koreanlearning.api.features.administration.service.ModuleGrantService;
import com.koreanlearning.api.features.contentmanagement.dto.LearningContentDto.Snapshot;
import com.koreanlearning.api.features.contentmanagement.service.LearningContentService;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest({LearningContentController.class, ModuleGrantController.class})
@Import({SecurityConfiguration.class, LearningContentControllerTest.TestUsers.class})
class LearningContentControllerTest {
    private static final String BASE = "/api/v1/learning-catalog";
    @Autowired private MockMvc mvc;
    @MockitoBean private LearningContentService service;
    @MockitoBean private ModuleGrantService grants;

    @TestConfiguration
    static class TestUsers {
        @Bean
        InMemoryUserDetailsManager users() {
            return new InMemoryUserDetailsManager(User.withUsername("manager@example.test")
                    .password("{noop}fixture-password").roles("MANAGER").build());
        }
    }

    @Test
    void loginEstablishesSessionWithAssignedModules() throws Exception {
        when(grants.modulesFor(argThat(user -> user != null && user.getName().equals("manager@example.test"))))
                .thenReturn(List.of("hangul"));
        var result = mvc.perform(post(BASE + "/login").with(csrf()).param("username", "manager@example.test")
                        .param("password", "fixture-password"))
                .andExpect(status().isNoContent()).andReturn();
        var session = (MockHttpSession) result.getRequest().getSession(false);
        mvc.perform(get(BASE + "/session").session(session)).andExpect(status().isOk())
                .andExpect(jsonPath("$.role").value("manager"))
                .andExpect(jsonPath("$.managerModules[0]").value("hangul"));
    }

    @Test
    void publicSessionProvidesCsrfAndStaffReadRequiresPermissions() throws Exception {
        when(service.read("hangul")).thenReturn(new Snapshot(0, List.of()));
        mvc.perform(get(BASE + "/session")).andExpect(status().isOk())
                .andExpect(jsonPath("$.role").value("learner"))
                .andExpect(jsonPath("$.csrfToken").isNotEmpty());
        mvc.perform(get(BASE + "/staff/hangul")).andExpect(status().isUnauthorized());
        mvc.perform(get(BASE + "/staff/hangul").with(user("manager").roles("MANAGER")))
                .andExpect(status().isOk());
        mvc.perform(get(BASE + "/staff/hangul").with(user("learner").roles("LEARNER")))
                .andExpect(status().isForbidden());
        mvc.perform(get(BASE + "/staff/hangul").with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk());
    }

    @Test
    void mutationAllowsManagerOrAdminAndRequiresCsrf() throws Exception {
        String body = "{\"version\":0,\"action\":\"publish\"}";
        var manager = user("manager").roles("MANAGER");
        when(grants.modulesFor(argThat(user -> user != null && user.getName().equals("manager"))))
                .thenReturn(List.of("hangul"));
        mvc.perform(put(BASE + "/staff/hangul/item").with(manager)
                .contentType(MediaType.APPLICATION_JSON).content(body)).andExpect(status().isForbidden());
        mvc.perform(put(BASE + "/staff/hangul/item").with(csrf()).with(user("admin").roles("ADMIN"))
                .contentType(MediaType.APPLICATION_JSON).content(body)).andExpect(status().isOk());
        mvc.perform(put(BASE + "/staff/hangul/item").with(csrf()).with(user("learner").roles("LEARNER"))
                .contentType(MediaType.APPLICATION_JSON).content(body)).andExpect(status().isForbidden());
        mvc.perform(get(BASE + "/staff/topik").with(manager)).andExpect(status().isOk());
    }

    @Test
    void onlyAdminCanReplaceManagerGrants() throws Exception {
        String path = BASE + "/admin/manager-grants";
        when(grants.replace(List.of("topik"))).thenReturn(new ModuleGrants("manager@example.test", List.of("topik")));
        String body = "{\"modules\":[\"topik\"]}";
        mvc.perform(put(path).with(csrf()).with(user("manager").roles("MANAGER"))
                .contentType(MediaType.APPLICATION_JSON).content(body)).andExpect(status().isForbidden());
        mvc.perform(put(path).with(csrf()).with(user("admin").roles("ADMIN"))
                .contentType(MediaType.APPLICATION_JSON).content(body)).andExpect(status().isOk())
                .andExpect(jsonPath("$.modules[0]").value("topik"));
    }
}
