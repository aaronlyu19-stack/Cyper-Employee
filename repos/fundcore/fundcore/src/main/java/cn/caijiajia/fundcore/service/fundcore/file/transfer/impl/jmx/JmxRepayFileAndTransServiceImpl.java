package cn.caijiajia.fundcore.service.fundcore.file.transfer.impl.jmx;

import cn.caijiajia.fundcore.annotation.FileGenType;
import cn.caijiajia.fundcore.bo.common.FileTransferBo;
import cn.caijiajia.fundcore.bo.common.FileTransferNode;
import cn.caijiajia.fundcore.configuration.FileTransferConfigs;
import cn.caijiajia.fundcore.enums.FileGenTypeEnum;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.file.s3.S3FileTransferService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.SequenceUtil;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * @Description: 还款详细信息
 * @Author: zhanghua
 * @CreateDate: 2019-09-03 16:35
 * @UpdateUser: zhanghua
 * @UpdateDate: 2019-09-03 16:35
 * @UpdateRemark:
 * @Version: 1.0
 */
@Slf4j
@Service
@FileGenType(value = FileGenTypeEnum.REPAY)
public class JmxRepayFileAndTransServiceImpl implements JmxFileAndTransService {

    @Autowired
    private S3FileTransferService s3FileTransferService;
    @Autowired
    private FileTransferConfigs fileTransferConfigs;
    @Autowired
    protected SequenceUtil sequenceUtil;
    @Autowired
    private JmxRepayAndTransferService jmxRepayAndTransferService;

    private static final String U_REPAY_FILE = "d.%s.reconcil.repay";


    private static final String S3_FILE_PATH = "Reconciliation_JMX/%s/repay";


    @Override
    public FileTransferNode createTransFile(FileTransferBo fileGenBo) {
        FileTransferNode finalNode = null;
        FileTransferNode transferNode = null;
        String bank = DbKeyThreadlocalStore.getBankThreadLocal();
        FileGenTypeEnum fileGenType = fileGenBo.getFileGenType();
        int fileNum = fileTransferConfigs.getSplitNum().get(bank);
        Map<String, List<String>> lists = jmxRepayAndTransferService.getGenInfos(bank, fileGenBo.getExecDate());
        for (String str : lists.keySet()) {
            int divideNum = lists.get(str).size() / fileNum;
            int splitNum = lists.get(str).size() % fileNum == 0 ? divideNum : divideNum + 1;
            if (CollectionUtils.isEmpty(lists.get(str))) {
                splitNum = splitNum + 1;
            }
            for (int i = 0; i < splitNum; i++) {
                String name = null;
                if (str.equals("REPAY")) {
                    name = new StringBuilder().
                            append("repayment_").append(DateUtils.dateToString(DateUtils.addDay(fileGenBo.getExecDate(), 1), DateStyle.YYYYMMDD)).append(String.format("_%03d", i + 1)).append(".txt").toString();
                } else {
                    name = new StringBuilder()
                            .append("overdue_").append(DateUtils.dateToString(DateUtils.addDay(fileGenBo.getExecDate(), 1), DateStyle.YYYYMMDD)).append(String.format("_%03d", i + 1)).append(".txt").toString();
                }
                // 上传文件流
                if (!s3FileTransferService.uploadStrings(new StringBuilder().append(String.format(S3_FILE_PATH, DateUtils.dateToString(DateUtils.addDay(fileGenBo.getExecDate(), 1), DateStyle.YYYYMMDD))).append("/").append(name).toString(),
                        "txt", lists.get(str) != null ? lists.get(str).stream().skip(i * fileNum).limit(fileNum).collect(Collectors.joining()).trim() : "")) {
                    log.warn("{}上传S3失败", fileGenType);
                }
                Map<String, Object> ext = Maps.newHashMap();
                ext.put("fileName", name);
                FileTransferNode tmpNode = FileTransferNode.builder()
                        .bizSerial(UUID.randomUUID().toString().replaceAll("-", ""))
                        .interfaceId(String.format(U_REPAY_FILE, bank.toLowerCase()))
                        .fileName(new StringBuilder().append(String.format(S3_FILE_PATH, DateUtils.dateToString(DateUtils.addDay(fileGenBo.getExecDate(), 1), DateStyle.YYYYMMDD))).append("/").append(name).toString())
                        .ext(ext)
                        .build();
                if (transferNode == null) {
                    finalNode = tmpNode;
                } else {
                    transferNode.setNext(tmpNode);
                }
                transferNode = tmpNode;
                if (transferNode == null) {
                    log.warn("当前无信息上传");
                }
            }
        }
        return finalNode;
    }
}
