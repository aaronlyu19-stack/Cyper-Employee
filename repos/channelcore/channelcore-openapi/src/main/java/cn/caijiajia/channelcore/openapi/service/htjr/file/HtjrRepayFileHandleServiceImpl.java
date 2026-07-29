package cn.caijiajia.channelcore.openapi.service.htjr.file;

import cn.caijiajia.channelcore.config.constants.ReconFileTypeEnum;
import cn.caijiajia.channelcore.config.service.file.BaseConfigFilePushDataService;
import cn.caijiajia.channelcore.config.service.file.IFileHandleService;
import cn.caijiajia.channelcore.config.service.file.vo.FileInfo;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LendOrderWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.ReconFileConfig;
import cn.caijiajia.channelcore.dal.mybatis.model.RepayOrder;
import cn.caijiajia.channelcore.integration.http.feign.repayengine.RepayengineFeignClient;
import cn.caijiajia.channelcore.openapi.entity.htjr.HtjrRepayFile;
import cn.caijiajia.channelcore.service.common.repay.IRepayBasicService;
import cn.caijiajia.repayengine.common.resp.RepayApplyResultResp;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.csv.CSVParser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 还款文件
 *
 * @author wangtaotao
 * @date 2024/6/3
 */
@Slf4j
@Service
public class HtjrRepayFileHandleServiceImpl extends BaseConfigFilePushDataService implements IFileHandleService {

    @Autowired
    private LendOrderWrapMapper lendOrderWrapMapper;
    @Autowired
    private IRepayBasicService repayBasicService;
    @Autowired
    private RepayengineFeignClient repayFeignClient;
    /**
     * 渠道
     * @return
     */
    @Override
    public String channel() {
        return SystemConstant.HTJR_ROUTENAME;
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

        LendOrder lendOrder = lendOrderWrapMapper.queryByOrderNoAndChannel(lineList.get(0), reconFileConfig.getChannel());
        RepayOrder repayOrder = repayBasicService.queryByInnerSerial(lineList.get(2));

        Map<String,String> params=new HashMap<>();
        params.put("bizSerial",lineList.get(2));
        RepayApplyResultResp repayApplyResultResp = repayFeignClient.queryApplyResult(params);
        HtjrRepayFile htjrRepayFile = new HtjrRepayFile();
        htjrRepayFile.setUserId(lendOrder.getCuid());
        htjrRepayFile.setTransNo(lendOrder.getSerial());
        htjrRepayFile.setOutOrderNo(lendOrder.getSerial());
        htjrRepayFile.setRepayNo(Objects.nonNull(repayOrder)?repayOrder.getSerial():null);
        htjrRepayFile.setOutRepayNo(Objects.nonNull(repayOrder)?repayOrder.getSerial():lineList.get(2));
        htjrRepayFile.setAmount(repayApplyResultResp.getSuccessAmount().longValue());
        htjrRepayFile.setTermNo(Integer.valueOf(lineList.get(1)));

        int stageAmount = Integer.parseInt(lineList.get(4))
                + Integer.parseInt(lineList.get(5))
                + Integer.parseInt(lineList.get(6))
                + Integer.parseInt(lineList.get(7))
                + Integer.parseInt(lineList.get(8))
                + Integer.parseInt(lineList.get(9));

        htjrRepayFile.setTermAmount((long) stageAmount);
        htjrRepayFile.setTermPrincipal(Long.valueOf(lineList.get(4)));
        htjrRepayFile.setTermInterest(Long.valueOf(lineList.get(5)));
        htjrRepayFile.setTermPrinPenalty((long) (Integer.parseInt(lineList.get(8))+Integer.parseInt(lineList.get(9))));
        htjrRepayFile.setTermPrinPenalty(0L);
        htjrRepayFile.setTermFee(Long.valueOf(lineList.get(7)));
        htjrRepayFile.setTermInsuranceAmount(Long.valueOf(lineList.get(6)));
        htjrRepayFile.setTermGuaranteeAmount(0L);
        htjrRepayFile.setRepaySource(Objects.nonNull(repayOrder)?"OPPO":"OTHER");
        htjrRepayFile.setRepayTime(lineList.get(23));
        htjrRepayFile.setTermOverPayment(0L);
        htjrRepayFile.setReductionAmount(0L);
        htjrRepayFile.setTermReductionAmount(0L);
        htjrRepayFile.setCouponNo("");
        dataInfos.add(htjrRepayFile);
    }

    /**
     * 判断是否需要加密。
     *
     * @return 总是返回true，表示需要加密。
     */
    @Override
    public boolean isEncrypt() {
        return false;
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
        return null;
    }

}
