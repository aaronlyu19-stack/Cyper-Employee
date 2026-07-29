package cn.caijiajia.fundcore.service.fundcore.file.transfer.impl;

import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.fundcore.annotation.FileGenType;
import cn.caijiajia.fundcore.bo.common.FileTransferBo;
import cn.caijiajia.fundcore.bo.condition.StagePlanCondition;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.FileGenTypeEnum;
import cn.caijiajia.fundcore.feign.obtiandata.resp.user.UserApplyInfoResp;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.user.ObtainUserInfoService;
import cn.caijiajia.fundcore.support.BfFlowParam;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.SequenceUtil;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Strings;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * 待扣文件
 */
@Slf4j
@Service
@FileGenType(value = FileGenTypeEnum.WAITWITHHOLDFILE)
public class WaitWithholdGenAndTransferService extends FileGenAndTransferFlowService {

    private static final ThreadLocal<String> DATE_STR = new ThreadLocal<>();
    private static final String SPLIT_SYMBOL = "#";
    private static final String REPAY_SUCCEED = "1";
    private static final String REPAY_FAIL = "3";
    private static final String SQL_1000_LIMIT = "id limit 1000";
    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private Configs configs;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private ObtainUserInfoService obtainUserInfoService;


    @Override
    public List<String> getGenInfos(String bank, Date execDt) {
        List<String> resultList = new ArrayList<>();
        //还款成功
        StagePlanCondition stagePlanCondition = StagePlanCondition.builder()
                .fundStatus(StagePlanStatusEnum.LENDING.name())
                .hbStatus(StagePlanStatusEnum.PAY_OFF.name())
                .hbRepaidTimeBetween(Lists.newArrayList(new DateTime(execDt).withTimeAtStartOfDay().toDate(),
                        new DateTime(execDt).plusDays(1).withTimeAtStartOfDay().toDate()))
                .repayDateGreaterOrEqual(new DateTime(execDt).minusDays((configs.getFundcoreRepayGracePeriod().get(bank))).toDate())
                .orderBy(SQL_1000_LIMIT)
                .build();

        List<StagePlan> planList = stagePlanService.listByCondition(stagePlanCondition);
        while (CollectionUtils.isNotEmpty(planList)) {
            resultList.addAll(getGenStagePlanInfo(planList, REPAY_SUCCEED, execDt));
            stagePlanCondition = StagePlanCondition.builder()
                    .fundStatus(StagePlanStatusEnum.LENDING.name())
                    .hbStatus(StagePlanStatusEnum.PAY_OFF.name())
                    .hbRepaidTimeBetween(Lists.newArrayList(new DateTime(execDt).withTimeAtStartOfDay().toDate(),
                            new DateTime(execDt).plusDays(1).withTimeAtStartOfDay().toDate()))
                    .repayDateGreaterOrEqual(new DateTime(execDt).minusDays((configs.getFundcoreRepayGracePeriod().get(bank))).toDate())
                    .idGreater(planList.get(planList.size() - 1).getId())
                    .orderBy(SQL_1000_LIMIT)
                    .build();
            planList = stagePlanService.listByCondition(stagePlanCondition);
        }

        //逾期未还款的-失败(宽限期)
        for (int i = 0; i <= configs.getFundcoreRepayGracePeriod().get(bank); i++) {

            StagePlanCondition condition = StagePlanCondition.builder()
                    .fundStatus(StagePlanStatusEnum.LENDING.name())
                    .hbStatus(StagePlanStatusEnum.LENDING.name())
                    .repayDate(new DateTime(execDt).minusDays(i).toDate())
                    .build();

            List<String> stagePlanFail = getGenStagePlanInfo(stagePlanService.listByCondition(condition), REPAY_FAIL, execDt);
            if (CollectionUtils.isNotEmpty(stagePlanFail)) {
                resultList.addAll(stagePlanFail);
            }
        }

        //逾期后还款-失败(宽限期) 逾期后无需传，中原会代偿
//        for (int i = 0; i <= configs.getFundcoreRepayGracePeriod().get(bank); i++) {
//            StagePlanExample stagePlanCompensateFailExample = new StagePlanExample();
//            stagePlanCompensateFailExample.createCriteria()
//                    .andFundStatusEqualTo(StagePlanStatusEnum.LENDING.name())
//                    .andHbStatusEqualTo(StagePlanStatusEnum.PAY_OFF.name())
//                    .andHbRepaidTimeBetween(new DateTime(execDt).withTimeAtStartOfDay().toDate(),
//                            new DateTime(execDt).plusDays(1).withTimeAtStartOfDay().toDate())
//                    .andRepayDateEqualTo(new DateTime(execDt).minusDays(i).toDate());
//            List<String> stagePlanCompensateFail = getGenStagePlanInfo(stagePlanMapper.selectByExample(stagePlanCompensateFailExample), REPAY_FAIL, execDt);
//            if (CollectionUtils.isNotEmpty(stagePlanCompensateFail)) {
//                resultList.addAll(stagePlanCompensateFail);
//            }
//        }
        return resultList;
    }

    private List<String> getGenStagePlanInfo(List<StagePlan> stagePlans, String repayStatus, Date execDt) {
        if (CollectionUtils.isEmpty(stagePlans)) {
            return null;
        }
        List<String> resultList = new ArrayList<>();
        UserApplyInfoResp userInfo = null;
        String orderNo = null;
        for (StagePlan stagePlan : stagePlans) {
            if (StringUtils.isEmpty(orderNo) || !stagePlan.getStageOrderNo().equals(orderNo)) {
                userInfo = getCustInfo(stagePlan.getStageOrderNo());
            }
            orderNo = stagePlan.getStageOrderNo();
            resultList.add(new StringBuilder(stagePlan.getStageOrderNo())
                    .append(SPLIT_SYMBOL)
                    .append(stagePlan.getStageNo())
                    .append(SPLIT_SYMBOL)
                    .append(repayStatus)
                    .append(SPLIT_SYMBOL)
                    .append(userInfo.getName())
                    .append(SPLIT_SYMBOL)
                    .append(userInfo.getIdentificationNo())
                    .append(SPLIT_SYMBOL)
                    .append(DateUtils.dateToString(execDt, DateStyle.YYYY_MM_DD))
                    .toString());
        }
        return resultList;
    }

    private UserApplyInfoResp getCustInfo(String stageOrderNo) {
        // 订单
        StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(stageOrderNo);
        //判断校验
        UserApplyInfoResp userInfo = obtainUserInfoService.getUserInfo(stageOrder.getUid());
        return userInfo;
    }


    /**
     * 创建文件生成和上传的流程
     *
     * @param execDt
     * @param bank
     * @param fgType
     */
    @Override
    public void genAndTransfer(Date execDt, String bank, FileGenTypeEnum fgType) {
        try {
            String dateStr = DateUtils.dateToString(execDt, DateStyle.YYYYMMDD);
            DATE_STR.set(dateStr);
            // 创建文件生成及上传的决策流
            BfFlowParam param = createGenFlowParam(bank, fgType, execDt);
            // 创建合并决策流
            BfFlowParam ftParam = createMergeFlowParam(bank, fgType, param, execDt);
            // 批量插入事务流（同事务）
            bizFlowFactory.createBizFlowBatch(Lists.newArrayList(param, ftParam));

            // 执行创建的决策流
            threadFactory.runTask(param.getBizSerial(), param.getBsKey(), bank);
            if (ftParam != null) {
                // 执行创建的决策流(如果无合并的情况则不执行)
                threadFactory.runTask(ftParam.getBizSerial(), ftParam.getBsKey(), bank);
            }
        } finally {
            DATE_STR.remove();
        }
    }


    @Autowired
    private SequenceUtil sequenceUtil;

    /**
     * 创建生成文件流参数
     *
     * @param bank
     * @param fgType
     * @return
     */
    @Override
    protected BfFlowParam createGenFlowParam(String bank, FileGenTypeEnum fgType, Date execDate) {
        String fgTypeName = fgType.name().toLowerCase();
        String dateStr = DATE_STR.get();
        if (StringUtils.isEmpty(dateStr)) {
            dateStr = DateUtils.dateToString(execDate, DateStyle.YYYYMMDD);
        }
        /**
         * 文件生成决策流
         */
        log.info("文件配置内容:{},生成类型:{}", JSONObject.toJSONString(fileTransferConfigs.getGenAndTransferConfig()),
                fgTypeName);
        String bsKey = fileTransferConfigs.getGenAndTransferConfig().get(fgTypeName).getGen();
        String seqNo = sequenceUtil.getSequenceValue();
        String subBizSerial = String.format("FG_%s_%s_%s_%s", bank, fgType, dateStr, seqNo);
        String fileName = new StringBuilder().append(bank).append("/").append(fgType.name().toLowerCase()).append("/")
                .append(execDate).append(".dat").toString().toLowerCase();
        FileTransferBo fileTransferBo = FileTransferBo.builder()
                .fileName(fileName).contentType("dat").bank(bank)
                .fileGenType(fgType).execDate(execDate).build();
        return BfFlowParam.builder().bsKey(bsKey)
                .bizSerial(subBizSerial)
                .facts(Maps.newHashMap())
                .bo(fileTransferBo).build();
    }

    /**
     * 创建合并流参数
     *
     * @param bank
     * @param fgType
     * @return
     */
    private BfFlowParam createMergeFlowParam(String bank, FileGenTypeEnum fgType, BfFlowParam param, Date execDate) {
        String fgTypeName = fgType.name().toLowerCase();
        // 文件传输决策流
        String ftBsKey = fileTransferConfigs.getGenAndTransferConfig().get(fgTypeName).getTransfer();
        // 文件生成决策流
        String fgBsKey = fileTransferConfigs.getGenAndTransferConfig().get(fgTypeName).getGen();
        if (Strings.isNullOrEmpty(ftBsKey)) {
            return null;
        }

        String dateStr = DATE_STR.get();
        if (StringUtils.isEmpty(dateStr)) {
            dateStr = DateUtils.dateToString(execDate, DateStyle.YYYYMMDD);
        }
        // 封装文件传输流参数
        String seqNo = sequenceUtil.getSequenceValue();
        String bizSerial = String.format("FT_%s_%s_%s_%s", bank, fgType, dateStr, seqNo);
        List<String> fgBizSerials = Lists.newArrayList(param.getBizSerial());
        List<String> subFileNames = Lists.newArrayList(((FileTransferBo) param.getBo()).getFileName());
        // 此处决定了文件网关的interfaceId的值，规则为：u.资方名称.文件生成类型
        FileTransferBo bo = FileTransferBo.builder()
                .bank(bank).fgBsKey(fgBsKey).subFileNames(subFileNames).fileGenType(fgType)
                .fileName(((FileTransferBo) param.getBo()).getFileName()).fgBizSerials(fgBizSerials).contentType("dat").execDate(new DateTime(execDate.getTime()).plusDays(1).toDate()).build();
        return BfFlowParam.builder().bsKey(ftBsKey).bizSerial(bizSerial).facts(Maps.newHashMap()).bo(bo).build();
    }

}
