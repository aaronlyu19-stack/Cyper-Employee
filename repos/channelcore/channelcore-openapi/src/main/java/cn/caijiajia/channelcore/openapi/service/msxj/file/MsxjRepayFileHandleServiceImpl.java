package cn.caijiajia.channelcore.openapi.service.msxj.file;

import cn.caijiajia.channelcore.config.constants.ReconFileTypeEnum;
import cn.caijiajia.channelcore.config.service.file.BaseConfigFilePushDataService;
import cn.caijiajia.channelcore.config.service.file.IFileHandleService;
import cn.caijiajia.channelcore.config.service.file.vo.FileInfo;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.BindCardWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LendOrderWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.RepayOrderWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.*;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderInfoResp;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderPlanResp;
import cn.caijiajia.channelcore.enums.RepayTypeEnum;
import cn.caijiajia.channelcore.openapi.entity.msxj.MsxjRepayFile;
import cn.caijiajia.channelcore.service.bo.repay.RepayPlanReq;
import cn.caijiajia.channelcore.service.common.repay.IRepayPlanService;
import cn.caijiajia.channelcore.utils.DateUtil;
import cn.caijiajia.channelcore.utils.NumberUtil;
import cn.caijiajia.feignclient.RepayFeignClient;
import cn.caijiajia.loan.common.constants.StagePlanStatus;
import cn.caijiajia.repayengine.common.enums.PayType;
import cn.caijiajia.repayengine.common.req.QueryDeductBillReq;
import cn.caijiajia.repayengine.common.resp.QueryDeductBillResp;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.List;
import java.util.Objects;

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
public class MsxjRepayFileHandleServiceImpl extends BaseConfigFilePushDataService implements IFileHandleService {

    @Autowired
    private LendOrderWrapMapper lendOrderWrapMapper;
    @Autowired
    private UserApplyWrapMapper userApplyWrapMapper;
    @Autowired
    private BindCardWrapMapper bindCardWrapMapper;
    @Autowired
    private RepayOrderWrapMapper repayOrderWrapMapper;
    @Resource
    private IRepayPlanService repayPlanService;
    @Autowired
    private RepayFeignClient repayFeignClient;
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
        return ReconFileTypeEnum.REPAY_FILE.getCode();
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
     * 处理数据行，解析并填充贷款文件信息。
     *
     * @param lineList 数据行列表，包含贷款相关信息。
     * @param reconFileConfig 对账文件配置，用于获取渠道信息。
     * @param dataInfos 存储处理后的贷款文件信息列表。
     */
    @Override
    public void processData(List<String> lineList, ReconFileConfig reconFileConfig, List<FileInfo> dataInfos) {

        MsxjRepayFile msxjRepayFile = (MsxjRepayFile) dataInfos.stream()
                .filter(e -> e.getKey().equals(lineList.get(2)))
                .findFirst().orElse(null);

        Integer stage = Integer.parseInt(lineList.get(1));
        LendOrder lendOrder = lendOrderWrapMapper.queryByOrderNoAndChannel(lineList.get(0), reconFileConfig.getChannel());
        if(Objects.isNull(msxjRepayFile)){

            RepayOrder repayOrder = repayOrderWrapMapper.queryByInnerSerial(lineList.get(2));
            UserApply userApply = userApplyWrapMapper.getUserApplyPassByCuid(lendOrder.getCuid(), lendOrder.getChannel());

            msxjRepayFile = new MsxjRepayFile();
            msxjRepayFile.setKey(lineList.get(2));

            msxjRepayFile.setRepayNo(Objects.nonNull(repayOrder) ? repayOrder.getSerial() : "");
            msxjRepayFile.setPartnerRepayNo(Objects.nonNull(repayOrder) ? repayOrder.getSerial() : lineList.get(2));
            msxjRepayFile.setUniqueId(lendOrder.getCuid());
            msxjRepayFile.setApplyNo(userApply.getSerial());
            msxjRepayFile.setLoanNo(lendOrder.getSerial());
            msxjRepayFile.setRepayDate(DateUtil.convert2Str(DateUtil.convert2Date(lineList.get(3), DateUtil.STANDARD_DATE_TIME_FORMAT), DateUtil.STANDARD_DATE_FORMAT));
            msxjRepayFile.setRepayNoticeTime(lineList.get(3));
            msxjRepayFile.setRepayMode(getRepayType(lineList.get(22), repayOrder));


            QueryDeductBillReq req = new QueryDeductBillReq();
            req.setRepayApplyNo(lineList.get(2));
            req.setPageNum(0);
            req.setPageSize(50);
            QueryDeductBillResp queryDeductBillResp = repayFeignClient.queryDeductBillForDataManage(req);

            if(CollectionUtils.isNotEmpty(queryDeductBillResp.getDeductBillVoList())){
                PayType payType = queryDeductBillResp.getDeductBillVoList().get(0).getPayType();
                switch (payType){
                    case DEBIT_CARD:
                        msxjRepayFile.setCardType("001");
                        BindCard bindCard = bindCardWrapMapper.queryByCuidAndChannelAndCardNo(lendOrder.getCuid(), lendOrder.getChannel(), queryDeductBillResp.getDeductBillVoList().get(0).getPayInstrumentNo());
                        if(Objects.nonNull(bindCard)){
                            msxjRepayFile.setCardNo(bindCard.getBankCardNo());
                            msxjRepayFile.setBankName(bindCard.getBankName());
                            msxjRepayFile.setBankCode(bindCard.getBankCode());
                        }
                        break;
                    case ALIPAY_API:
                        msxjRepayFile.setCardType("002");
                        break;
                    case WECHAT_PAY:
                        msxjRepayFile.setCardType("003");
                        break;
                    default:
                        break;
                }
            }

            dataInfos.add(msxjRepayFile);
        }

        msxjRepayFile.setRepayCapital(addAmount(msxjRepayFile.getRepayCapital(),lineList.get(4)));
        msxjRepayFile.setRepayInterest(addAmount(msxjRepayFile.getRepayInterest(),lineList.get(5)));
        msxjRepayFile.setRepaySvcFee(NumberUtil.fen2Yuan(0,4));
        msxjRepayFile.setRepayCashFee(NumberUtil.fen2Yuan(0,4));
        msxjRepayFile.setRepaySettleFee(addAmount(msxjRepayFile.getRepaySettleFee(),lineList.get(7)));
        msxjRepayFile.setRepayInsuFee(addAmount(msxjRepayFile.getRepayInsuFee(),lineList.get(6)));
        msxjRepayFile.setRepayPenaltyInt(addAmount(msxjRepayFile.getRepayPenaltyInt(),lineList.get(8)));
        msxjRepayFile.setRepayOtherFee(addAmount(msxjRepayFile.getRepayOtherFee(),lineList.get(9)));


        if(Objects.equals(lendOrder.getStage(), stage)){
            RepayPlanReq repayPlanReq = RepayPlanReq.builder()
                    .orderNo(lendOrder.getOrderNo())
                    .build();
            OrderInfoResp orderInfoResp = repayPlanService.getRepayPlanV2(repayPlanReq);

            OrderPlanResp planResp = orderInfoResp.getPlans().stream()
                    .filter(orderPlanResp -> stage.equals(orderPlanResp.getStageNo()))
                    .findFirst().orElse(null);
            if(Objects.nonNull(planResp)
                    && StagePlanStatus.PAY_OFF.name().equals(planResp.getLendStatus())
                    && planResp.getRepaidAt().before(planResp.getRepaymentDate())){
                msxjRepayFile.setRepayType("003");
            }
        }

        Date repayDate = DateUtil.fromStr(lineList.get(23),DateUtil.STANDARD_DATE_TIME_FORMAT);
        Date repayAt = DateUtil.fromStr(lineList.get(3), DateUtil.STANDARD_DATE_TIME_FORMAT);

        if(repayAt.after(DateUtil.getDateAddN(repayDate,1))){
            msxjRepayFile.setOverduePay(1);
        }
    }

    private String getRepayType(String repayForm, RepayOrder repayOrder) {
        if (RepayTypeEnum.MANUAL_REPAY.name().equals(repayForm)) {
            if (Objects.nonNull(repayOrder)) {
                return "001";
            } else {
                return "005";
            }
        }
        if (RepayTypeEnum.AUTO_DEDUCT.name().equals(repayForm)){
            return "002";
        }
        return "005";
    }

    /**
     * 对给定的金额进行累加。
     * 如果初始金额为null，则默认为0，并设置精度为4位小数，使用半上舍入的舍入模式。
     * 参数val通过转换函数转换为BigDecimal类型后，与初始金额累加。
     * 此函数确保了金额累加的精度控制和null安全性。
     *
     * @param s 初始金额，可以为null。
     * @param val 待累加的金额，以字符串形式提供，将被转换为BigDecimal类型。
     * @return 累加后的金额。
     */
    private BigDecimal addAmount(BigDecimal s,String val){
        // 如果初始金额s为null，初始化为0，并设置精度为4位小数，舍入模式为半上舍入
        if(Objects.isNull(s)){
            s = new BigDecimal(0).setScale(4,RoundingMode.HALF_UP);
        }
        // 将val转换为BigDecimal类型，并累加到s上，返回累加后的结果
        return s.add(NumberUtil.fen2Yuan(val,4));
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
