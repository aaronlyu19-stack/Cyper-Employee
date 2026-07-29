package cn.caijiajia.fundcore.job.fix;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.fundcore.bo.fundcorebo.LendProcessParam;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.job.base.FundcoreJobExecutor;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.esign.push.ESignMsgSendCompositeService;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Splitter;
import com.google.common.collect.Lists;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

/**
 * 格式： 资方 ｜协议别名 ｜ 订单号，订单号
 * @author machi
 */
@JobInfo
public class BqdGrxxcxFixJob extends FundcoreJobExecutor {

    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private ESignMsgSendCompositeService eSignMsgSendService;


    @Override
    protected void executeInternal(String externalData) {
        List<String> split = Splitter.on("|").splitToList(externalData);
        String bank = split.get(0);
        DbKeyThreadlocalStore.setBankThreadLocal(bank);

        //bqdbank.grxxcx
        List<String> eSignInterfaceIds = Lists.newArrayList(split.get(1));
        List<String> orderNos = Splitter.on(",").splitToList(split.get(3));

        for (String orderNo: orderNos){
            StageOrder order = stageOrderService.getStageOrderByStageOrderNo(orderNo);
            LendForm lendForm = new LendForm();
            lendForm.setAssetId(order.getAssetId());
            lendForm.setUid(order.getUid());
            lendForm.setBank(order.getFund());
            lendForm.setBizSerial(order.getBizSerial());
            lendForm.setStageOrderNo(order.getStageOrderNo());
            lendForm.setTotalStage(order.getTotalStage());
            lendForm.setAmount(order.getAmount());

            JSONObject jsonObject = new JSONObject();

            LendTransBo lendTransBo = LendTransBo.builder()
                    .lendForm(lendForm)
                    .eSignInterfaceIds(Lists.newArrayList(eSignInterfaceIds)) //协议别名
                    .bank(order.getFund())
                    .dataJson(jsonObject)
                    .lendProcess(LendProcessParam.builder()
                            .build())
                    .build();

            eSignMsgSendService.pushESignMsg(eSignInterfaceIds, lendTransBo);
        }
    }

    @Override
    protected String analysisDbKey(String externalData) {
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.BQDBANK.name());
        return externalData;
    }

}
