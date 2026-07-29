package cn.caijiajia.accountingoperation.bo.reserverepay;

import cn.caijiajia.accountingoperation.common.constants.ReserveMigrateGrayEnum;
import cn.caijiajia.accountingoperation.common.constants.ReserveMigrateLevelEnum;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * @author maxinyu
 * @description:线下还款预约迁移配置(loancore功能迁移到AO)
 * @date 2023-10-26 10:09
 */
@Data
public class ReserveFlowMigrateConfigBo {

    /**
     * 迁移阶段
     * DOUBLE,SINGLE,OPEN
     */
    private ReserveMigrateLevelEnum migratelevel;

    /**
     * loancore灰度
     */
    private ReserveMigrateGrayEnum loanFlag;

    /**
     * AO灰度
     */
    private ReserveMigrateGrayEnum aoFlag;

    /**
     * 内部方法调用
     */
    private ReserveMigrateGrayEnum innerFlag;

    /**
     * ReserveMigrateGrayEnum.GRAY 时生效
     */
    private List<String> grayUidPrefixList = new ArrayList<>();

}
