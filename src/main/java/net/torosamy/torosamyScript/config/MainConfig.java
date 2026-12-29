package net.torosamy.torosamyScript.config;

import net.torosamy.torosamyCore.config.IConfigManage;


import java.util.List;

public class MainConfig implements IConfigManage {
    public EventOption swapHandEvent = new EventOption();

    public EventOption joinEvent = new EventOption();

    public EventOption quitEvent = new EventOption();

    public class EventOption implements IConfigManage {
        public Boolean enabled;
        public List<String> actions;
    }

    public Double walkScriptTolerance;

}
