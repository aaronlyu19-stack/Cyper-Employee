package cn.caijiajia.fundcore.service.fundcore.file.transfer.impl.repay.resolve.yillion;

import cn.caijiajia.filegw.common.req.FileGwTransferReq;
import cn.caijiajia.filegw.common.req.SubFileTransferReq;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.common.FileTransferNode;
import cn.caijiajia.fundcore.service.fundcore.file.transfer.impl.IFileReqBuilder;
import cn.caijiajia.fundcore.util.UuidUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.google.common.collect.Lists;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * 亿联银行传输文件构造
 *
 * @Author wangjingyuan
 * @Date 2020/6/13 5:33 下午
 * @Version 1.0
 **/
@Service
@SupportBank(value = BankEnum.YILLION, supportBanks = {BankEnum.BQDBANK,BankEnum.YLYXBANK})
public class YillionFileReqBuilder implements IFileReqBuilder {

    @Value("${aws.s3.bucketName.bankgateway}")
    private String bucketName;

    /**
     * 构造亿联生成器
     *
     * @param node
     * @return
     */
    @Override
    public FileGwTransferReq build(FileTransferNode node) {
        String bizSerial = UuidUtils.getUuid();
        SubFileTransferReq req = SubFileTransferReq.builder()
                .srcFileId(node.getFileName())
                .s3Bucket(bucketName)
                .build();
        return FileGwTransferReq.builder()
                .bizSerial(bizSerial)
                .interfaceId(node.getInterfaceId())
//                .srcPath(node.getFileName())
                .extField(node.getExt())
                .subFileTransferReqs(Lists.newArrayList(req))
                .build();
    }
}
