package cn.caijiajia.fundcore.service.fundcore.esign.push.impl;

import cn.caijiajia.awsservice.S3Service;
import cn.caijiajia.bankgateway.common.bo.GetLoanUseResp;
import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.fundcore.bo.common.EsignMsg;
import cn.caijiajia.fundcore.bo.config.EsignConfig;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.ContractConstant;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.feign.obtiandata.resp.card.CardVo;
import cn.caijiajia.fundcore.feign.obtiandata.resp.user.UserApplyInfoResp;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.esign.push.IESignMsgSendService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.card.ObtainCardService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.user.ObtainUserInfoService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.FeeToMaxUtils;
import cn.caijiajia.fundcore.util.MoneyUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.*;
import java.math.RoundingMode;
import java.util.*;

import static cn.caijiajia.fundcore.constant.ContractConstant.*;

/**
 * @author liuhai
 * @Date : 2023/6/27
 */
@Slf4j
@Service
public class PacfcJkhtEsignService implements IESignMsgSendService {
    private static List<String> list;

    private final String resultPath="PACFC/contractRepair/pacfc-loanUsage";
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private ObtainCardService obtainCardService;
    @Autowired
    private ObtainUserInfoService obtainUserInfoService;
    @Autowired
    private S3Service s3Service;
    @Value("${aws.s3.bucketName.bankgateway}")
    private String bucketName;
    @Autowired
    private Configs configs;

    public EsignMsg encapsulateMsg(EsignConfig.BankEsignInfo bankESignInfo, LendTransBo lendTransBo) {
        //读取文件,并且加载到内存中
        if(list==null){
            InputStream in = s3Service.downloadFile(bucketName, resultPath);
            list=new ArrayList<>();
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(in))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    list.add(line);
                }
            } catch (IOException e) {
                log.info("平安订单对应借款用途文件分析失败!!"+e.getMessage());
                return null;
            }
        }
        LendForm lendForm = lendTransBo.getLendForm();
        String stageOrderNo = lendForm.getStageOrderNo();
        String loanUsage= list.stream().filter(e->e.substring(0,17).equals(stageOrderNo)).findAny().get().substring(17);
        lendTransBo.getLendForm().setComUseType(loanUsage);
        StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(stageOrderNo);
        EsignMsg eSignMsg = EsignMsg.builder().bizSerial(stageOrder.getStageOrderNo())
                .borrowerUid(stageOrder.getUid()).templateCode(bankESignInfo.getTemplateCode()).repair("true").build();
        CardVo cardVo = obtainCardService.getCardInfo(stageOrder.getLendCardNo());
        UserApplyInfoResp resp = obtainUserInfoService.getUserInfo(lendForm.getUid());
        Map<String, Object> parms=new HashMap<>();
        parms.put(REPAY_CARD_NO, stageOrder.getLendCardNo());
        parms.put(REPAY_CARD_NAME,cardVo == null ? "" : cardVo.getBankName());
        parms.put(LEND_CARD_NO,stageOrder.getLendCardNo());
        parms.put(LEND_CARD_NAME,cardVo == null ? "" : cardVo.getBankName());
        parms.put(PRINCIPLE,MoneyUtil.fen2YuanString(stageOrder.getAmount()));
        parms.put(STAGE,stageOrder.getTotalStage().toString());
        parms.put(USER_MOBILE,resp.getMobile());
        parms.put(CAPITAL_PRINCIPLE, FeeToMaxUtils.change(MoneyUtil.fen2Yuan(stageOrder.getAmount()).intValue()));
        parms.put(CONTACT_ADDR,resp.getIdentAddress());
        parms.put(IRR_FEE_RATE,stageOrder.getInterestRate().setScale(2, RoundingMode.HALF_DOWN).toString());
        parms.put(FEE_RATE,stageOrder.getInterestRate().setScale(2, RoundingMode.HALF_DOWN).toString());
        parms.put(SIGN_DAY, DateUtils.dateToString(stageOrder.getBizDate(), DateStyle.YYYY_MM_DD_CN));
        parms.put(USER_EMAIL, resp.getEmail());
        parms.put(USER_NAME,resp.getName());
        parms.put(CONTRACT_NO_NEW,stageOrder.getTransSerial());
        parms.put(USER_ID_NO,resp.getIdentificationNo());
        List<GetLoanUseResp> loanUseResps = configs.getLoanUseConfig().get(lendTransBo.getBank());
        if (CollectionUtils.isEmpty(loanUseResps)) {
            loanUseResps = configs.getLoanUseConfig().get("DEFAULT");
        }
        if (CollectionUtils.isNotEmpty(loanUseResps)) {
            String otherKey = "999";
            GetLoanUseResp useResp = loanUseResps.stream().filter(loanUseResp -> loanUseResp.getKey().equals(lendTransBo.getLendForm().getComUseType())).findFirst()
                    .orElse(loanUseResps.stream().filter(loanUseResp -> loanUseResp.getKey().equals(otherKey)).findFirst()
                            .orElse(GetLoanUseResp.builder().label("个人消费").build()));
            parms.put(LOAN_USAGE,useResp.getLabel());
        }
        eSignMsg.setParam(parms);
        return eSignMsg;
    }

}
