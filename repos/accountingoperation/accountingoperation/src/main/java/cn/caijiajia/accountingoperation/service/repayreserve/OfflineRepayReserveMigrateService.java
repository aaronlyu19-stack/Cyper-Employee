package cn.caijiajia.accountingoperation.service.repayreserve;

import cn.caijiajia.accountingoperation.bo.reserverepay.ReserveFlowMigrateConfigBo;
import cn.caijiajia.accountingoperation.common.constants.ReserveMigrateGrayEnum;
import cn.caijiajia.accountingoperation.configuration.Configs;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 预约还款迁移灰度处理类
 * uid灰度:uid为预约线下还款用户id
 * @author maxinyu
 */
@Service
public class OfflineRepayReserveMigrateService {

    @Autowired
    private Configs configs;

    /**
     * loancore灰度逻辑[接口转发,内部方法切换公共配置]
     * 双写:调用方切换,双写阶段loancore和AO都写预约记录(受单写限制:false生效)
     * 单写:调用方全量切换到AO.loancore[灰度外]继续写,AO全写(不受双写限制)
     * @param uid
     * @return
     */
    public boolean loanGray(String uid) {
        ReserveFlowMigrateConfigBo migrateConfig = configs.getReserveFlowMigrateConfig();
        List<String> uidList = migrateConfig.getGrayUidPrefixList();
        switch (migrateConfig.getLoanFlag()) {
            case TRUE:
                return true;
            case FALSE:
                return false;
            case GRAY:
                return !uidGrayFlag(uid, uidList);
        }
        return true;
    }

    /**
     * 内部方法切换逻辑
     * 双写不灰度
     * 单写全量
     * @return
     */
    public boolean aoGray(String uid) {
        ReserveFlowMigrateConfigBo migrateConfig = configs.getReserveFlowMigrateConfig();
        return gray(migrateConfig.getAoFlag(), uid, migrateConfig.getGrayUidPrefixList());
    }

    /**
     * 内部方法调用
     * 双写不调
     * 单写灰度调用
     * @param uid
     * @return
     */
    public boolean innerGray(String uid) {
        ReserveFlowMigrateConfigBo migrateConfig = configs.getReserveFlowMigrateConfig();
        return gray(migrateConfig.getInnerFlag(), uid, migrateConfig.getGrayUidPrefixList());
    }

    private boolean gray(ReserveMigrateGrayEnum grayTag, String uid, List<String> grayUids) {
        switch (grayTag) {
            case TRUE:
                return true;
            case FALSE:
                return false;
            case GRAY:
                return uidGrayFlag(uid, grayUids);
        }
        return true;
    }

    /**
     * uid灰度逻辑
     * @param uid
     * @param grayUids
     * @return
     */
    public boolean uidGrayFlag(String uid, List<String> grayUids) {
        for (String preUid : grayUids) {
            if(uid.startsWith(preUid)) {
                return true;
            }
        }
        return false;
    }


    /**AO内部双写灰度-一阶段灰度，二阶段true****/
    public boolean doubleGrayFlag(String uid) {
        ReserveFlowMigrateConfigBo grayConfig = configs.getReserveFlowGrayConfig();
        if(ReserveMigrateGrayEnum.TRUE.equals(grayConfig.getAoFlag())) {
            return true;
        }
        return uidGrayFlag(uid, grayConfig.getGrayUidPrefixList());
    }

}
