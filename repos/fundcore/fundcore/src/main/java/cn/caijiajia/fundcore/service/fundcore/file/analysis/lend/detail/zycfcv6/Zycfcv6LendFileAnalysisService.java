package cn.caijiajia.fundcore.service.fundcore.file.analysis.lend.detail.zycfcv6;

import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.common.FileTransferBo;
import cn.caijiajia.fundcore.bo.common.SingleAssembleResult;
import cn.caijiajia.fundcore.bo.fundcorebo.OrderExtendBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.feign.obtiandata.resp.card.CardVo;
import cn.caijiajia.fundcore.feign.obtiandata.resp.user.UserApplyInfoResp;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.file.analysis.lend.detail.AbstractLendDetailAnalysisService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.card.ObtainCardService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.user.ObtainUserInfoService;
import cn.caijiajia.fundcore.service.jointloan.JointLoanService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.MoneyUtil;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 *  Zycfcv6LendFileAnalysisService 处理放款对账文件生成，上传给资方，以符合资方监管要求
 *  @desc  ：放款文件
 *  @auth  ：majc
 *  @date  ：2024/12/23
 **/
@Slf4j
@Service
@SupportBank(BankEnum.ZYCFCV6)
public class Zycfcv6LendFileAnalysisService extends AbstractLendDetailAnalysisService {

    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private ObtainUserInfoService obtainUserInfoService;
    @Autowired
    private ObtainCardService obtainCardService;
    @Autowired
    private Configs configs;
    @Autowired
    private JointLoanService jointLoanService;

    /**
     * 组装文件头信息
     * 该方法用于创建一个JSON字符串，其中包含了文件传输的一些元数据信息，如内容行数和执行日期
     * 这些信息用于在文件传输过程中标识和处理文件
     *
     * @param fileTransferBo 文件传输业务对象，包含了文件传输所需的基本信息
     * @return 返回一个包含文件头信息的JSON字符串
     */
    @Override
    public String assembleFileHead(FileTransferBo fileTransferBo) {
        // 创建一个JSONObject实例用于存储文件头信息
        JSONObject headJson = new JSONObject();

        // 将文件内容的行数放入JSON对象中，作为数据量的标识
        headJson.put("sum_bs", fileTransferBo.getContentLineNum());

        // 将执行日期格式化为"YYYY-MM-DD"字符串后放入JSON对象，作为时间标识
        headJson.put("sum_dt", DateUtils.dateToString(fileTransferBo.getExecDate(), DateStyle.YYYY_MM_DD.getValue()));

        // 返回包含文件头信息的JSON字符串
        return headJson.toJSONString();
    }

    /**
     * 根据指定的银行和执行日期获取源数据
     *
     * @param bank 银行标识，用于区分不同的银行配置
     * @param executeDate 执行日期，用于查询成功的分期订单
     * @return 返回一个包含源数据的字符串列表，如果查询不到数据则返回null
     */
    @Override
    public List<String> getSourceData(String bank, Date executeDate) {
        // 查询指定日期成功的分期订单
        List<StageOrder> stageOrders = stageOrderService.querySuccessStageOrderWithBLOB(executeDate);
        // 如果分期订单列表为空，则直接返回null
        if (CollectionUtils.isEmpty(stageOrders)) {
            return null;
        }
        // 过滤掉联合贷的订单
        stageOrders = stageOrders.stream()
                .filter(stageOrder -> {
                    if (StringUtils.isBlank(stageOrder.getRespInfo())) {
                        return false;
                    }
                    JSONObject response = JSON.parseObject(stageOrder.getRespInfo());
                    return Boolean.FALSE.equals(response.getBoolean("jointLoan"));
                })
                .collect(Collectors.toList());
        // 使用流处理将分期订单映射为所需的JSON字符串格式
        List<String> contentList = stageOrders.stream().map(order -> {
            try {
                // 根据订单号获取详细的分期订单信息
                StageOrder stageOrder = stageOrderService.getStageOrderWithBLOBsByOrderNo(order.getStageOrderNo());
                // 如果订单不存在，则抛出异常
                if (stageOrder == null) {
                    throw new CjjServerException(ErrorResponse.STAGE_PLAN_NOT_FOUND_CODE, "订单不存在:" + order.getStageOrderNo());
                }
                // 获取用户申请信息
                UserApplyInfoResp userInfo = obtainUserInfoService.getUserInfo(stageOrder.getUid());
                // 获取银行卡信息
                CardVo cardInfo = obtainCardService.getCardInfo(stageOrder.getLendCardNo());
                // 创建一个JSON对象来存储借贷信息
                JSONObject lendInfoJson = new JSONObject();
                // 证件类型
                lendInfoJson.put("id_typ", "20");
                // 证件号码
                lendInfoJson.put("id_no", userInfo.getIdentificationNo());
                // 合同编号
                lendInfoJson.put("dn_seq", stageOrder.getFundAccountNo());
                // 借据编号
                lendInfoJson.put("loan_no", stageOrder.getLoanReceiptNo());
                // 姓名
                lendInfoJson.put("cust_name", userInfo.getName());
                // 发起方业务流水号
                lendInfoJson.put("cooppf_appl_cde", stageOrder.getTransSerial());
                // 交易类型
                lendInfoJson.put("trade_typ", "01");
                // 交易金额
                lendInfoJson.put("real_down_amt", MoneyUtil.fen2Yuan(stageOrder.getAmount()));
                // 借据起息日
                lendInfoJson.put("loan_actv_dt", DateUtils.dateToString(stageOrder.getBizDate(), DateStyle.YYYY_MM_DD.getValue()));
                // 产品编码
                lendInfoJson.put("loan_typ", configs.getBankProperties().get(bank).get("loanType").toString());
                // 银行卡号
                lendInfoJson.put("rpym_ac_no", cardInfo.getCardNo());
                // 提款状态
                lendInfoJson.put("dn_sts", "01");
                // 返回JSON字符串
                return lendInfoJson.toJSONString();
            } catch (CjjServerException e) {
                log.warn("Zycfcv6LendFileAnalysisService,{}", JSONObject.toJSONString(order), e);
                throw e;
            }
        }).collect(Collectors.toList());

        // 构建单个组装结果对象
        SingleAssembleResult singleAssembleResult = SingleAssembleResult.builder().contentList(contentList).build();
        // 返回包含单个组装结果的列表
        return Arrays.asList(JSONObject.toJSONString(singleAssembleResult));
    }


    @Override
    public String analysis(String bank, String evidence) {
        return evidence;
    }
}
