package cn.caijiajia.fundcore.service.fundcore.credit.handler;

import cn.caijiajia.fundcore.bo.credit.CreditContext;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.domain.CreditInfoSnapshot;
import cn.caijiajia.fundcore.domain.CreditInfoSnapshotWithBLOBs;
import cn.caijiajia.fundcore.domain.CreditInfoWithBLOBs;
import cn.caijiajia.fundcore.enums.credit.CreditHandlerType;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * Created by huangshimin on 2024/1/31.
 */
@Slf4j
@Component
public class CreditInfoSnapshotHandler extends AbstractCreditInfoHandler {


    @Override
    public void handler(CreditContext context) {
        try {

            LendTransBo lendTransBo = context.getLendTransBo();
            CreditInfoWithBLOBs creditInfo = context.getCreditInfo() != null ? context.getCreditInfo() : creditInfoService.queryCreditInfoWithBLOBs(lendTransBo.getCreditInfoCondition());
            if (creditInfo == null) {
                log.info("用户{}没有找到授信记录", context.getUid());
                return;
            }

            // 是否需要记录快照，有些场景需要添加多次快照，流水号相同，会被跳过，所以添加一个是否新增快照的标志
            CreditInfoSnapshot creditInfoSnapshot = creditInfoSnapshotService.queryCreditInfoSnapshotByBizSerialAndGroup(creditInfo.getRsv3(), creditInfo.getShareGroup());
            if (creditInfoSnapshot == null || context.isNeedUpdateCreditInfoSnapshot()) {
                CreditInfoSnapshotWithBLOBs creditInfoSnapshotWithBLOBs = buildCreditInfoItem(creditInfo);
                if (creditInfoSnapshot == null) {
                    creditInfoSnapshotService.insertCreditInfoSnapshot(creditInfoSnapshotWithBLOBs);
                } else {
                    // 不为空，则更新
                    creditInfoSnapshotWithBLOBs.setId(creditInfoSnapshot.getId());
                    creditInfoSnapshotService.updateByPrimaryKeySelective(creditInfoSnapshotWithBLOBs);
                }

            }
        } catch (Exception e) {
            log.info("当前资方{},uid:{},新增授信快照失败", context.getFund(), context.getUid(), e);
        }
    }

    @Override
    public String getCreditHandlerType() {
        return CreditHandlerType.CREDIT_INFO_SNAPSHOT.name();
    }
}
