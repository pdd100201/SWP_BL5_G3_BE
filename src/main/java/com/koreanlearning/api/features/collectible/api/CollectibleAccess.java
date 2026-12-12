package com.koreanlearning.api.features.collectible.api;
import tools.jackson.databind.node.ObjectNode;
public interface CollectibleAccess { ObjectNode collectibles(String user, String type, int page, int size); }
