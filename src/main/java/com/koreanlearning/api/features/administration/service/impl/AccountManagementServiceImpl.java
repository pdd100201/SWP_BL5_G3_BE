package com.koreanlearning.api.features.administration.service.impl;
import com.koreanlearning.api.features.administration.service.AccountManagementService;
import com.koreanlearning.api.features.account.api.AccountAccess;
import com.koreanlearning.api.shared.api.ApiData;
import java.util.Set;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.*;
@Service
public class AccountManagementServiceImpl implements AccountManagementService {
 private final AccountAccess accounts;
 private final ObjectMapper json;
 public AccountManagementServiceImpl(AccountAccess accounts,ObjectMapper json) { this.accounts=accounts; this.json=json; }
 public JsonNode list(String query,int page,int size) {
  var parameters=new com.koreanlearning.api.shared.api.CatalogQuery(query,page,size);
  return json.valueToTree(com.koreanlearning.api.shared.api.CatalogPage.from(
    accounts.listAccounts(parameters.keyword(),parameters.limit(),parameters.offset()),parameters));
 }
 @Transactional public void update(String actor,long id,JsonNode input) {
  String role=ApiData.text(input,"role",16),status=ApiData.text(input,"status",16);
  if(!Set.of("LEARNER","MANAGER","ADMIN").contains(role)||!Set.of("ACTIVE","LOCKED").contains(status))throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
  var target=accounts.lockAccount(id);
  if(actor.equalsIgnoreCase(target.get("email"))&&(!role.equals("ADMIN")||!status.equals("ACTIVE")))
   throw new ResponseStatusException(HttpStatus.CONFLICT,"Cannot revoke your own administration access");
  accounts.updateAccess(id,role,status);
 }
 @Transactional public JsonNode create(JsonNode input) {
  return accounts.createAccount(ApiData.text(input,"email",254),ApiData.text(input,"password",72),ApiData.text(input,"displayName",100),ApiData.text(input,"role",16));
 }
}
