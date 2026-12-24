package com.daldon.skiing.client.multimedia;
import journeymap.api.v2.client.IClientAPI;
import journeymap.api.v2.client.IClientPlugin;
/** Optional compile-only integration for JourneyMap's 1.20.1 v2 API. No API classes redistributed. */
@journeymap.api.v2.common.JourneyMapPlugin(apiVersion="2.0.0")
public final class JourneyMapPlugin implements IClientPlugin {
 @Override public String getModId(){return "daldonsskiing";}
 @Override public void initialize(IClientAPI api){MapSources.registerJourneyMap(api);}
}
