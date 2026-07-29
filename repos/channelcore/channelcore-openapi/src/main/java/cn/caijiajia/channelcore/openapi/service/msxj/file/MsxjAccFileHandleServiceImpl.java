package cn.caijiajia.channelcore.openapi.service.msxj.file;

import cn.caijiajia.accountbalance.common.constant.AccountStatusEnum;
import cn.caijiajia.channelcore.config.constants.ReconFileTypeEnum;
import cn.caijiajia.channelcore.config.service.file.BaseConfigFilePushDataService;
import cn.caijiajia.channelcore.config.service.file.IFileHandleService;
import cn.caijiajia.channelcore.config.service.file.vo.FileInfo;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.ReconFileConfig;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderInfoResp;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderPlanResp;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.QueryCreditResponse;
import cn.caijiajia.channelcore.openapi.constant.msxj.MsxjAccountStatus;
import cn.caijiajia.channelcore.openapi.constant.msxj.MsxjFreezeStatus;
import cn.caijiajia.channelcore.openapi.entity.msxj.MsxjAccFile;
import cn.caijiajia.channelcore.service.bo.repay.RepayPlanReq;
import cn.caijiajia.channelcore.service.common.credit.ICreditQueryService;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.common.repay.IRepayPlanService;
import cn.caijiajia.channelcore.utils.DateUtil;
import cn.caijiajia.channelcore.utils.NumberUtil;
import cn.caijiajia.loan.common.constants.StageOrderStatus;
import cn.caijiajia.loan.common.constants.StagePlanStatus;
import cn.caijiajia.riskaccountengine.common.resp.BlockCodeQueryResp;
import cn.caijiajia.riskaccountengine.feignclient.BlockCodeFeignClient;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * <pre>
 * 马上消费渠道文件转换服务接口
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/6/3
 */
@Slf4j
@Service
public class MsxjAccFileHandleServiceImpl extends BaseConfigFilePushDataService implements IFileHandleService {

    @Resource
    private ICreditQueryService creditQueryService;
    @Resource
    private ILendBasicService lendBasicService;
    @Resource
    private IRepayPlanService repayPlanService;
    @Autowired
    private BlockCodeFeignClient blockCodeFeignClient;
    @Autowired
    private MsxjFileUtils msxjFileUtils;

    /**
     * 渠道
     * @return
     */
    @Override
    public String channel() {
        return SystemConstant.MSXJ_ROUTENAME;
    }

    /**
     * 文件
     * @return
     */
    @Override
    public String fileType() {
        return ReconFileTypeEnum.ACCOUNT_FILE.getCode();
    }


    /**
     * 处理文件数据的具体实现方法。
     * 本方法重写了抽象方法handleFileData，旨在针对特定格式的文件（如CSV文件），进行数据处理。
     * 具体处理逻辑委托给了handleData方法进行实现。
     *
     * @param csvParser 用于解析CSV文件的解析器，提供对CSV文件数据的访问和解析功能。
     * @param batchNo 本次数据处理的批次编号，用于标识和跟踪数据处理的批次。
     * @param reconFileConfig 对比文件的配置信息，包含文件路径、格式等配置，用于指导文件数据的处理。
     * @param dataInfos 待处理的文件信息列表，每个FileInfo对象代表文件中的一个数据记录。
     * @return 处理后的文件信息列表，可能包含了处理过程中产生的新信息或修改后的信息。
     */
    @Override
    public List<FileInfo> handleFileData(CSVParser csvParser, String batchNo, ReconFileConfig reconFileConfig, List<FileInfo> dataInfos) {
        return this.handleData(csvParser, batchNo, reconFileConfig, dataInfos);
    }

    /**
     * 处理数据行，根据用户ID和配置信息，查询并计算用户的还款相关信息。
     *
     * @param lineList 数据行列表，包含用户信息和订单信息等。
     * @param reconFileConfig 对账文件配置信息，用于获取渠道等配置参数。
     * @param dataInfos 存储处理后的文件信息列表，用于累积处理结果。
     */
    @Override
    public void processData(List<String> lineList, ReconFileConfig reconFileConfig, List<FileInfo> dataInfos) {
        String channel = reconFileConfig.getChannel();
        String uid = lineList.get(0);
        // 通过用户的ID和渠道信息查询用户的信用额度
        QueryCreditResponse queryCreditResponse = creditQueryService.creditQuery(uid, channel);
        MsxjAccFile msxjAccFile = new MsxjAccFile();
        msxjAccFile.setUniqueId(lineList.get(1));
        msxjAccFile.setApplyNo(lineList.get(2));
        List<LendOrder> lendOrderList = lendBasicService.queryLendSuccessOrdersByCuidAndChannel(queryCreditResponse.getUserId(), channel);
        List<Date> repayDateList = Lists.newArrayList();
        int currentExceedDay = 0;
        //待还金额
        int unpaidAmt = 0;
        Integer remainPrincipal = 0;
        Integer remainAmt = 0;
        Integer overduePrincipal = 0;
        Integer overduePaidAmt = 0;
        Date minRepayDay = null;
        if (CollectionUtils.isNotEmpty(lendOrderList)) {
            List<OrderInfoResp> orderInfoResps = lendOrderList.stream().map(lendOrder -> {
                RepayPlanReq repayPlanReq = RepayPlanReq.builder()
                        .orderNo(lendOrder.getOrderNo())
                        .build();
                return repayPlanService.getRepayPlanV2(repayPlanReq);
            }).collect(Collectors.toList());

            // 所有分期逾期天数
            List<Integer> exceedDayList = Lists.newArrayList();
            orderInfoResps.forEach(orderInfoResp -> {
                orderInfoResp.getPlans().forEach(orderPlanResp -> {
                    repayDateList.add(orderPlanResp.getRepaymentDate());
                    int exceedDay;
                    if (StagePlanStatus.PAY_OFF.name().equals(orderPlanResp.getLendStatus())) {
                        exceedDay = DateUtil.getDiffDays(orderPlanResp.getRepaymentDate(), orderPlanResp.getRepaidAt());
                    } else {
                        exceedDay = DateUtil.getDiffDays(orderPlanResp.getRepaymentDate(), new Date());
                    }
                    if (exceedDay > 0) {
                        exceedDayList.add(exceedDay);
                    }
                });
            });
            //历史最大逾期天数
            msxjAccFile.setCpd(CollectionUtils.isNotEmpty(exceedDayList) ? exceedDayList.stream().mapToInt(Integer::valueOf).max().orElse(0) : 0);

            // 未结清订单
            List<OrderInfoResp> unPayOffList = orderInfoResps.stream()
                    .filter(orderInfoResp -> !StageOrderStatus.PAY_OFF.name().equals(orderInfoResp.getLendStatus()))
                    .collect(Collectors.toList());

            // 未结清分期
            List<OrderPlanResp> unPayOffStageList = Lists.newArrayList();

            if (CollectionUtils.isNotEmpty(unPayOffList)) {
                msxjAccFile.setDpd(unPayOffList.stream().mapToInt(OrderInfoResp::getExceedDay).max().orElse(0));
                currentExceedDay = unPayOffList.stream().mapToInt(OrderInfoResp::getExceedDay).max().orElse(0);

                for (OrderInfoResp orderInfoResp : unPayOffList) {
                    for (OrderPlanResp orderPlanResp : orderInfoResp.getPlans()) {
                        remainPrincipal += orderPlanResp.getLeftPrincipal();
                        remainAmt += orderPlanResp.getLeftAmount();
                        if (!StagePlanStatus.PAY_OFF.name().equals(orderInfoResp.getLendStatus())) {
                            unPayOffStageList.add(orderPlanResp);
                        }
                    }
                }
                //最小应还日
                minRepayDay = unPayOffStageList.stream().map(OrderPlanResp::getRepaymentDate).min(Comparator.comparing(Function.identity())).orElse(null);

                //到期和逾期分期
                for (OrderPlanResp orderPlanResp : unPayOffStageList) {
                    if (orderPlanResp.getRepaymentDate().before(new DateTime(new Date()).withTimeAtStartOfDay().toDate())) {
                        overduePrincipal += orderPlanResp.getLeftPrincipal();
                        overduePaidAmt += orderPlanResp.getLeftAmount();
                    }
                }

                unpaidAmt = unPayOffStageList.stream()
                        .filter(orderPlanResp -> orderPlanResp.getRepaymentDate().before(new Date()))
                        .mapToInt(OrderPlanResp::getLeftAmount).sum();

                //最近未到期金额
                if (unpaidAmt <= 0) {
                    for (OrderPlanResp orderPlanResp : unPayOffStageList) {
                        if(DateUtil.isSameDay(orderPlanResp.getRepaymentDate(), minRepayDay)){
                            unpaidAmt += orderPlanResp.getLeftAmount();
                        }
                    }
                }

            }
        }

        msxjAccFile.setUnpaidAmt(NumberUtil.fen2Yuan(unpaidAmt,4));
        msxjAccFile.setRemainPrincipal(NumberUtil.fen2Yuan(remainPrincipal,4));
        msxjAccFile.setRemainAmt(NumberUtil.fen2Yuan(remainAmt,4));
        msxjAccFile.setOverduePrincipal(NumberUtil.fen2Yuan(overduePrincipal,4));
        msxjAccFile.setOverduePaidAmt(NumberUtil.fen2Yuan(overduePaidAmt,4));
        msxjAccFile.setAccountStatus(MsxjAccountStatus.NORMAL.getCode());
        if (!AccountStatusEnum.ACTIVE.name().equals(queryCreditResponse.getAccountStatus()) ||
                (Objects.isNull(queryCreditResponse.getExpiryTime()) && queryCreditResponse.getExpiryTime().before(new Date()))) {
            msxjAccFile.setAccountStatus(MsxjAccountStatus.EXPIRE.getCode());
        }else{
            if (currentExceedDay > 0) {
                msxjAccFile.setAccountStatus(MsxjAccountStatus.OVERDUE.getCode());
            }
        }

        //冻结状态
        List<BlockCodeQueryResp> blockCodeQueryResps = blockCodeFeignClient.listBlockCodes(queryCreditResponse.getUid(), null, null);
        if (CollectionUtils.isNotEmpty(blockCodeQueryResps)) {
            List<BlockCodeQueryResp> collect = blockCodeQueryResps.stream().filter(blockCodeQueryResp -> Objects.isNull(blockCodeQueryResp.getExpireDate())).collect(Collectors.toList());
            if (CollectionUtils.isNotEmpty(collect)) {
                msxjAccFile.setFreezeStatus(MsxjFreezeStatus.PERMANENT.getCode());
            } else {
                msxjAccFile.setFreezeStatus(MsxjFreezeStatus.TEMPORARY.getCode());
            }
        }
        msxjAccFile.setAcctAmt(NumberUtil.fen2Yuan(queryCreditResponse.getLimit(),4));
        // 从费用率信息列表中提取最小的年费率
        Float annualFeeRate = CollectionUtils.isNotEmpty(queryCreditResponse.getLoanRate())?
                queryCreditResponse.getLoanRate().stream().min(Comparator.comparing(Function.identity())).orElse(null):null;
        // 如果找到了年费率，则将其设置到响应对象的指定路径
        if (Objects.nonNull(annualFeeRate)) {
            //授信利率
            msxjAccFile.setLoanRate(BigDecimal.valueOf(annualFeeRate).setScale(4, RoundingMode.HALF_UP));
        }
        msxjAccFile.setAvailableAmt(NumberUtil.fen2Yuan(queryCreditResponse.getMaxAmount(),4));
        msxjAccFile.setExcessAmt(new BigDecimal("0.0000"));

        Date lastRepayDate=null;
        Date nextRepayDate=null;

        if(CollectionUtils.isNotEmpty(repayDateList)){
           if(Objects.isNull(minRepayDay)){
               nextRepayDate = repayDateList.stream().min(Comparator.comparing(Function.identity())).orElse(null);
           }else{
               List<Date> lesslist = Lists.newArrayList();
               List<Date> morelist = Lists.newArrayList();
               for (Date date : repayDateList) {
                    if(date.after(minRepayDay)){
                        morelist.add(date);
                    }
                    if(date.before(minRepayDay)){
                        lesslist.add(date);
                    }
               }
               if(CollectionUtils.isNotEmpty(lesslist)){
                   lastRepayDate = lesslist.stream().max(Comparator.comparing(Function.identity())).orElse(null);
               }

               if(CollectionUtils.isNotEmpty(morelist)){
                   nextRepayDate = morelist.stream().min(Comparator.comparing(Function.identity())).orElse(null);
               }
           }

        }

        msxjAccFile.setOverdueDate(currentExceedDay>0 && Objects.nonNull(minRepayDay)?DateUtil.convert2Str(minRepayDay,DateUtil.STANDARD_DATE_FORMAT):null);
        msxjAccFile.setBeginDate(Objects.nonNull(queryCreditResponse.getApprovalTime())?DateUtil.convert2Str(new Date(queryCreditResponse.getApprovalTime()),DateUtil.STANDARD_DATE_FORMAT):null);
        msxjAccFile.setCollectionDate(currentExceedDay>0 && Objects.nonNull(minRepayDay)?DateUtil.convert2Str(minRepayDay,DateUtil.STANDARD_DATE_FORMAT):null);
        msxjAccFile.setEndDate(Objects.nonNull(queryCreditResponse.getExpiryTime())?DateUtil.convert2Str(queryCreditResponse.getExpiryTime(),DateUtil.STANDARD_DATE_FORMAT):null);
        msxjAccFile.setRepayDate(Objects.nonNull(minRepayDay)?DateUtil.convert2Str(minRepayDay,DateUtil.STANDARD_DATE_FORMAT):null);
        msxjAccFile.setLastRepayDate(Objects.nonNull(lastRepayDate)?DateUtil.convert2Str(lastRepayDate,DateUtil.STANDARD_DATE_FORMAT):null);
        msxjAccFile.setNextRepayDate(Objects.nonNull(nextRepayDate)?DateUtil.convert2Str(nextRepayDate,DateUtil.STANDARD_DATE_FORMAT):null);
        msxjAccFile.setKey(queryCreditResponse.getUserId());
        dataInfos.add(msxjAccFile);
    }

    /**
     * 判断是否需要加密。
     *
     * @return 总是返回true，表示需要加密。
     */
    @Override
    public boolean isEncrypt() {
        return true;
    }


    /**
     * 加密字符串列表。
     * 使用AES加密算法将列表中的字符串加密，并以Base64编码的形式返回加密后的字符串列表。
     * 如果输入的字符串列表为空，则返回null。
     *
     * @param context 待加密的字符串列表。
     * @return 加密后的字符串列表，以Base64编码表示。
     */
    @Override
    public byte[] encrypt(String context) {
        if (StringUtils.isBlank(context)) {
            return null;
        }
       return msxjFileUtils.encryptByAES(context.getBytes(StandardCharsets.UTF_8));
    }

}
