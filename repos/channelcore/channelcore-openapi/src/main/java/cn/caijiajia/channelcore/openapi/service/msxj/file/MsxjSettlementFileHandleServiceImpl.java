package cn.caijiajia.channelcore.openapi.service.msxj.file;

import cn.caijiajia.channelcore.config.constants.ReconFileTypeEnum;
import cn.caijiajia.channelcore.config.service.file.BaseConfigFilePushDataService;
import cn.caijiajia.channelcore.config.service.file.IFileHandleService;
import cn.caijiajia.channelcore.config.service.file.vo.FileInfo;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LendOrderWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.ReconFileConfig;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.openapi.entity.msxj.MsxjSettlementFile;
import cn.caijiajia.channelcore.utils.NumberUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.util.List;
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
public class MsxjSettlementFileHandleServiceImpl extends BaseConfigFilePushDataService implements IFileHandleService {

    @Autowired
    private LendOrderWrapMapper lendOrderWrapMapper;
    @Autowired
    private UserApplyWrapMapper userApplyWrapMapper;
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
        return ReconFileTypeEnum.SETTLEMENT_FILE.getCode();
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
     * 处理数据行，根据行列表、配置文件和信息列表生成结算文件对象并添加到信息列表中。
     *
     * @param lineList 行数据列表，包含结算文件的相关信息。
     * @param reconFileConfig 对账文件配置，用于获取渠道信息。
     * @param dataInfos 结算文件信息列表，用于存储处理后的结算文件对象。
     */
    @Override
    public void processData(List<String> lineList, ReconFileConfig reconFileConfig, List<FileInfo> dataInfos) {
        // 创建一个结算文件对象
        MsxjSettlementFile msxjSettlementFile = new MsxjSettlementFile();

        // 根据行数据设置结算文件的唯一标识、贷款编号、贷款金额和贷款日期
        msxjSettlementFile.setUniqueId(lineList.get(1));
        msxjSettlementFile.setLoanNo(lineList.get(2));
        msxjSettlementFile.setLoanAmt(NumberUtil.fen2Yuan(lineList.get(5), 4));
        msxjSettlementFile.setLoanDate(lineList.get(3));

        // 根据行数据中的序列号和渠道信息查询对应的贷款订单
        LendOrder lendOrder = lendOrderWrapMapper.queryBySerialAndChannel(lineList.get(2), reconFileConfig.getChannel());

        // 根据贷款订单的用户ID和渠道查询通过审核的用户申请信息
        UserApply userApply = userApplyWrapMapper.getUserApplyPass(lendOrder.getUid(), lendOrder.getChannel());
        if (userApply != null) {
            // 如果用户申请信息存在，则设置申请编号
            msxjSettlementFile.setApplyNo(userApply.getSerial());
        }

        // 查询用户在当前贷款之前的贷款订单
        // 查询并处理用户的贷款记录
        List<LendOrder> lendOrderList = lendOrderWrapMapper.queryLentOrdersByUidAndChannel(lendOrder.getUid(), lendOrder.getChannel());
        // 过滤出在当前贷款之前且订单号不等于当前贷款订单号的贷款订单
        List<LendOrder> lendOrders = lendOrderList.stream()
                .filter(e -> e.getCreatedAt().before(lendOrder.getCreatedAt()) && !e.getOrderNo().equals(lendOrder.getOrderNo()))
                .collect(Collectors.toList());

        // 根据之前的贷款订单数量设置首次贷款标志和结算比例，并计算结算金额
        if (lendOrders.size() >= 1) {
            msxjSettlementFile.setFirstLoan(0);
            msxjSettlementFile.setSettlementRatio("0.027");
            msxjSettlementFile.setSettlementAmt(new BigDecimal(lendOrder.getAmount()).multiply(new BigDecimal("0.027")).divide(new BigDecimal(100),4,RoundingMode.HALF_UP));
        } else {
            msxjSettlementFile.setFirstLoan(1);
            msxjSettlementFile.setSettlementRatio("0.02");
            msxjSettlementFile.setSettlementAmt(new BigDecimal(lendOrder.getAmount()).multiply(new BigDecimal("0.02")).divide(new BigDecimal(100),4,RoundingMode.HALF_UP));
        }

        // 将结算文件对象添加到信息列表中
        dataInfos.add(msxjSettlementFile);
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
