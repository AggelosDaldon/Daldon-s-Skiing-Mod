package com.daldon.skiing.client.multimedia;
import journeymap.client.api.IClientAPI;
import journeymap.client.api.IClientPlugin;
import journeymap.client.api.event.ClientEvent;
@journeymap.client.api.ClientPlugin
public final class JourneyMapLegacyPlugin implements IClientPlugin{
 @Override public String getModId(){return "daldonsskiing";}
 @Override public void initialize(IClientAPI api){MapSources.registerJourneyMap(api);}
 @Override public void onEvent(ClientEvent event){}
}
