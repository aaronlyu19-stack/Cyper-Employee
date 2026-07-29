package cn.caijiajia.hbloandeal.contants;

import lombok.Getter;

/**
 * 功能描述： 场景码
 *
 * @author liuhao
 * @email liuhao@lattebank.com
 * @date 2021/6/16 3:51 下午
 */

public enum RepaymentSceneCode {
    onl_usr_rep("用户主动还款"),
    api_usr_rep("API用户主动还款"),
    xdb_all_rep("小店邦还款"),
    off_anu_rep("线下还款手动入账"),
    off_aut_rep("线下还款自动入账"),
    early_settle_rep("用户提前结清");
    @Getter
    private final String caption;


    RepaymentSceneCode(String caption) {
        this.caption = caption;
    }

    public static String pickSeneCode(String channel) {
        if ("hb_ds".equals(channel)) {
            return RepaymentSceneCode.xdb_all_rep.name();
        } else if (channel.endsWith("API")) {
            return RepaymentSceneCode.api_usr_rep.name();
        } else {
            return RepaymentSceneCode.onl_usr_rep.name();
        }
    }
}
