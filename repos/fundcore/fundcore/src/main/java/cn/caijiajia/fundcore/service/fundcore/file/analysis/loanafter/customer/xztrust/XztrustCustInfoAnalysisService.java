package cn.caijiajia.fundcore.service.fundcore.file.analysis.loanafter.customer.xztrust;

import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.fundcorebo.LendProcessParam;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.feign.obtiandata.resp.user.UserApplyInfoResp;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.file.analysis.loanafter.customer.AbstractCustInfoAnalysisService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.user.ObtainUserInfoService;
import cn.caijiajia.fundcore.util.MoneyUtil;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.RoundingMode;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * 西藏南航资本需要的授信数据
 *
 * <p>
 * Created by huangshimin on 2019-11-07.
 */
@Slf4j
@Service
@SupportBank(BankEnum.XZTRUSTV2)
public class XztrustCustInfoAnalysisService extends AbstractCustInfoAnalysisService {

    @Autowired
    private ObtainUserInfoService obtainUserInfoService;
    @Autowired
    private Configs configs;
    @Autowired
    private StageOrderService stageOrderService;

    @Override
    public String analysis(String bank, String uid) {
        return null;
    }

    @Override
    public String analysis(String bank, String bizSerial, Map<String, Object> ext) {
        StageOrder order = stageOrderService.getStageOrderWithBLOBBizSerial(bizSerial);
        UserApplyInfoResp userInfo = obtainUserInfoService.getUserInfo(order.getUid());
        String projNo = configs.getFundAssetId().get(order.getAssetId());
        LendProcessParam lendProcessParam = JSONObject.parseObject(order.getRespInfo(), LendProcessParam.class);
        if (!StatusEnum.SUCCESS.equals(lendProcessParam.getCreditResult().getStatus())) {
            return null;
        }
        //根据入参的资金包筛选对应资金包数据
        if (!ext.get("assetId").toString().equals(order.getAssetId())) {
            return null;
        }

        StringBuilder builder = new StringBuilder();
        // 信托平台方
        builder.append("SHXZ").append("|");
        // 信托项目编号
        builder.append(projNo).append("|");
        // 信托计划期数
        builder.append(order.getAssetId().split("_")[1]).append("|");
        // 授信申请编号
        builder.append(lendProcessParam.getCreditApplyNo()).append("|");
        // 底层产品类别
        builder.append("|");
        // 客户号
        builder.append(order.getUid()).append("|");
        // 客户授信额度
        builder.append(MoneyUtil.fen2Yuan(order.getAmount())).append("|");
        // 客户可用额度
        builder.append(MoneyUtil.fen2Yuan(order.getAmount())).append("|");
        // 证件号码 脱敏 前四后四
        builder.append(userInfo.getIdentificationNo().replaceAll("(?<=\\w{4})\\w(?=\\w{4})", "*")).append("|");
        // 国籍
        builder.append("CHN|");
        // 职业（反洗钱）
        builder.append("12|");
        // 渠道标签
        builder.append("4|");
        // 利率
        builder.append(order.getGuaranteeFeePointcut().setScale(2, RoundingMode.HALF_UP)).append("|");
        // 利率类型
        builder.append("10").append("|");
        // 本次申请分期数
        builder.append(order.getTotalStage()).append("|");
        // 信托计划期数
        builder.append(order.getAssetId().split("_")[1]).append("|");
        // 状态
        builder.append("00");

        JSONObject jsonObject = new JSONObject();
        jsonObject.put("totalAmt", null);
        jsonObject.put("analysis", builder.toString());
        return jsonObject.toJSONString();
    }
}
