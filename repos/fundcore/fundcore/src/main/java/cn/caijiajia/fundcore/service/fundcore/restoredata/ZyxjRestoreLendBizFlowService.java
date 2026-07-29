package cn.caijiajia.fundcore.service.fundcore.restoredata;

import cn.caijiajia.bizflow.process.domain.BfProcessInfo;
import cn.caijiajia.bizflow.process.domain.BfProcessInfoExample;
import cn.caijiajia.bizflow.process.mapper.BfProcessInfoMapper;
import cn.caijiajia.fundcore.bo.common.QuotaHandleResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendProcessParam;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.support.BfFlowParam;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
public class ZyxjRestoreLendBizFlowService {
    @Autowired
    private BizFlowFactory bizFlowFactory;
    @Autowired
    private BfProcessInfoMapper bfProcessInfoMapper;
    @Autowired
    private Configs configs;

    private static final ThreadLocal<String> DATE_STR = new ThreadLocal<>();

    public void createBizFlow(String bizSerial, String bank) {
        try {
            Date execDt = new Date();
            String dateStr = DateUtils.dateToString(execDt, DateStyle.YYYYMMDD);
            DATE_STR.set(dateStr);

            BfProcessInfoExample bfProcessInfoExample = new BfProcessInfoExample();
            bfProcessInfoExample.createCriteria().andBizSerialEqualTo(bizSerial)
                    .andBeanNameEqualTo(configs.getRestoreProcess())
                    .andExecStatusEqualTo("SUCCESS");
            List<BfProcessInfo> bfProcessInfoList = bfProcessInfoMapper.selectByExample(bfProcessInfoExample);
            if (CollectionUtils.isEmpty(bfProcessInfoList)) {
                log.info("{}:中原消金修复放款数据process为空！", bizSerial);
                return;
            }
            BfProcessInfo bfProcessInfo = bfProcessInfoList.get(0);
            JSONObject paramJson = JSONObject.parseObject(bfProcessInfo.getParam());
            String value = paramJson.getString("value");
            if(value.equals("{}")){
                log.info("{}:中原消金修复放款数据param为空！", bizSerial);
                return;
            }
            LendTransBo lendTransBo = JSONObject.parseObject(value, LendTransBo.class);

            if(lendTransBo.getLendProcess()==null){
                lendTransBo.setLendProcess(LendProcessParam.builder().lendResult(
                        QuotaHandleResult.builder()
                                .status(StatusEnum.PROCESS)
                                .build()
                ).build());
            }

            if(lendTransBo.getLendProcess().getLendResult()==null){
                lendTransBo.getLendProcess().setLendResult(QuotaHandleResult.builder()
                        .status(StatusEnum.PROCESS)
                        .build());
            }

            if(lendTransBo.getDataJson()!=null&&lendTransBo.getDataJson().containsKey("imagesFile")){
                log.info("移除imagesFile流");
                lendTransBo.getDataJson().remove("imagesFile");
            }
            // 创建生成决策流
            BfFlowParam param = BfFlowParam.builder().bsKey(configs.getRestoreBizflowConfigs())
                    .bizSerial(UUID.randomUUID().toString())
                    .facts(Maps.newHashMap())
                    .bo(lendTransBo).build();
            // 批量插入事务流（同事务）
            bizFlowFactory.runBizFlow(bank, param.getBsKey(), param.getBizSerial(), param.getFacts(), param.getBo());
        } catch (Exception e) {
            log.warn("中原消金修复放款数据异常", e);
        } finally {
            DATE_STR.remove();
        }
    }
}
