package cn.caijiajia.hbloandeal.service.lendv4;

import cn.caijiajia.echo.common.resp.crm.spreadsheet.SpreadsheetLogsResp;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.lend.v2.trylend.TryLendV2Req;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.BooleanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 自动试算管理类
 *
 * @author gyk
 * @date 2022/10/21 10:30 AM
 */
@Slf4j
@Service
public class LendAutoSchemeService {

    @Autowired
    private Configs configs;

    @Autowired
    private OnlineLendService onlineLendService;

    /**
     * 是否自动试算
     *
     * @param req 借款第一步入参
     * @return 是否需要自动试算
     */
    public boolean autoSchemeManage(TryLendV2Req req) {
        try {
            boolean isOnline = onlineLendService.onlineLendAutoTrial(req.getScene());
            if (BooleanUtils.isTrue(isOnline)) {
                //check电销方案是否获取正常
                SpreadsheetLogsResp spreadsheetLogsResp = onlineLendService.queryOnlineLend(req.getUid(), true);
                if (null != spreadsheetLogsResp && null != spreadsheetLogsResp.getLendAmount()) {
                    return true;
                }
            }
        } catch (Exception e) {
            log.error("判断是否自动试算异常");
        }
        return configs.getNeedAutoTrialScheme() != 0;
    }

    /**
     * 自动试算金额
     * 此时缓存里的借款方案已经是和LE撮合后的
     *
     * @param req        借款第一步入参
     * @param lendAmount 借款金额
     * @return 是否需要哪些试算
     */
    public Integer autoSchemeLendAmount(TryLendV2Req req, Integer lendAmount) {
        //是否是电销借款
        boolean isOnline = onlineLendService.onlineLendAutoTrial(req.getScene());
        //非电销借款
        if (BooleanUtils.isNotTrue(isOnline)) {
            return lendAmount;
        }
        //调用电销系统获取用户借款方案
        SpreadsheetLogsResp resp = onlineLendService.queryOnlineLend(req.getUid(), true);
        if (null == resp) {
            return null;
        }
        return resp.getLendAmount();
    }
}
