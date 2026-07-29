package cn.caijiajia.fundcore.service.fundcore.file.analysis.settle.ygxjcfc;

import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.feign.obtiandata.resp.user.UserApplyInfoResp;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.file.analysis.settle.AbstractSettleFileAnalysisService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.user.ObtainUserInfoService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.SequenceUtil;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.Map;

/**
 * Created by huangshimin on 2021-06-04.
 */
@Service
@SupportBank(BankEnum.YGXJCFC)
public class YgxjcfcSettleFileAnalysisService extends AbstractSettleFileAnalysisService {

    @Autowired
    private StageOrderService stageOrderService;

    @Autowired
    private ObtainUserInfoService obtainUserInfoService;

    @Autowired
    private SequenceUtil sequenceUtil;

    @Override
    public String analysis(String bank, String evidence) {
        return null;
    }

    @Override
    public String analysis(String bank, String orderNo, Map<String, Object> ext) {

        StageOrder order = stageOrderService.getStageOrderByStageOrderNo(orderNo);

        UserApplyInfoResp userInfo = obtainUserInfoService.getUserInfo(order.getUid());

        Date fileDate = (Date) ext.get("fileDate");
        String fileDateStr = DateUtils.dateToString(fileDate, DateStyle.YYYY_MM_DD);

        StringBuilder builder = new StringBuilder();

        String appSerialNo = new StringBuilder("SHH001").append("6007").append(sequenceUtil.getSequenceValue()).toString();


        // 客户来源（合作方）
        builder.append("SHH001").append("|+|");
        // 请求时间
        builder.append(DateUtils.dateToString(fileDate, DateStyle.YYYYMMDDHHMMSS)).append("|+|");
        // 交易流水号
        builder.append(appSerialNo).append("|+|");
        // 证件类型
        builder.append("I").append("|+|");
        // 证件号码
        builder.append(userInfo.getIdentificationNo()).append("|+|");
        // 姓名
        builder.append(userInfo.getName()).append("|+|");
        // 用信审批申请编号
        builder.append(order.getTransSerial()).append("|+|");
        // 文件日期
        builder.append(fileDateStr);

        JSONObject jsonObject = new JSONObject();
        jsonObject.put("totalAmt", "");
        jsonObject.put("analysis", builder.toString());
        return jsonObject.toJSONString();
    }
}
