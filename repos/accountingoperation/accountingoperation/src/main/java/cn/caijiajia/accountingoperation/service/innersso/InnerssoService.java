package cn.caijiajia.accountingoperation.service.innersso;

import cn.caijiajia.accountingoperation.configuration.Configs;
import cn.caijiajia.innersso.feignclient.InnerssoRoleFeignClientV2;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * Name: InnerssoService<br>
 * Date: 2018/8/16<br>
 * Time: 下午5:30<br>
 *
 * @author yaocheng
 */
@Service
@Slf4j
public class InnerssoService {
    @Autowired
    private InnerssoRoleFeignClientV2 innerssoRoleFeignClientV2;
    @Autowired
    private Configs configs;

//    public String getPrimaryRole(String userId, List<String> roleIds) {
//        if (Configs.MOCK_FLAG_ON.equals(configs.getPrimaryRoleMockFlag())) {
//            log.info("current mock is on for {} ,attention please!", userId);
//            final RepayReverseConfig repayReverseConfig = configs.getRepayReverseConfig();
//            return Iterables.getFirst(repayReverseConfig.getCurrentRoleIds(), null);
//        } else {
//            return innerssoRpc.getPrimaryRole(userId, roleIds);
//        }
//    }
//
//    /**
//     * 线下还款mock角色
//     * @param userId
//     * @param roleIds
//     * @return
//     */
//    public String getOfflinePrimaryRole(String userId, List<String> roleIds) {
//        if (Configs.MOCK_FLAG_ON.equals(configs.getPrimaryRoleMockFlag())) {
//            log.info("current mock is on for {} ,attention please!", userId);
//            final OfflineRepayConfig offlineRepayConfig = configs.getOfflineRepayConfig();
//            return Iterables.getFirst(offlineRepayConfig.getCurrentRoleIds(), null);
//        } else {
//            return innerssoRpc.getPrimaryRole(userId, roleIds);
//        }
//    }
}
