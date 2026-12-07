package net.torosamy.torosamyReward.config;

import net.torosamy.torosamyCore.config.IConfigManage;
import org.bukkit.inventory.ItemStack;

import java.util.List;

public class MainConfig implements IConfigManage {
    public ItemStack rewardBoxSelectItems;
    public ItemStack rewardKitClaimItems;

    public List<Integer> fillItemSlots;

    public FirstJoin firstJoin = new FirstJoin();
    public class FirstJoin implements IConfigManage {
        public Boolean enabled;
        public List<String> actions;

        public WelcomeReward welcomeReward = new WelcomeReward();
        public class WelcomeReward implements IConfigManage {
            public Boolean enabled;
            public Integer time;
            public List<String> actions;
            public List<String> keys;
        }
    }


    public TimeCommand timeCommand = new TimeCommand();
    public class TimeCommand implements IConfigManage {
        public Boolean enabled;
    }
}
