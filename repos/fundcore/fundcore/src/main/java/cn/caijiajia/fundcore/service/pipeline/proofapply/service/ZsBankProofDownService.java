//package cn.caijiajia.fundcore.service.pipeline.proofapply.service;
//
//import cn.caijiajia.filegw.common.req.FileGwTransferReq;
//import cn.caijiajia.filegw.common.resp.FileGwTransferResp;
//import cn.caijiajia.fundcore.annotation.SupportBank;
//import cn.caijiajia.fundcore.bo.proofapply.CertApplyGwTransBo;
//import cn.caijiajia.fundcore.job.esign.qinnobank.service.CommonProofEnum;
//import cn.caijiajia.fundcore.service.gateway.filegw.FileGwTransferAdapter;
//import cn.caijiajia.fundcore.service.pipeline.proofapply.interfac.IProofDownServer;
//import cn.caijiajia.fundcore.util.UuidUtils;
//import cn.caijiajia.loanutil.enums.BankEnum;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.stereotype.Service;
//
//import java.util.HashMap;
//import java.util.Map;
//
///**
// * @author liuhai
// * @Date : 2023/12/25
// */
//@Slf4j
//@Service
//@SupportBank(BankEnum.ZSBANK)
//public class ZsBankProofDownService implements IProofDownServer {
//    private  final String INTERFACE_ID="d.%s.voucher.transfer";
//
//    @Autowired
//    private FileGwTransferAdapter fileGwTransferAdapter;
//
//    @Autowired
//    ProofApplyCertService proofApplyCertService;
//    @Override
//    public FileGwTransferResp downLoadProof(CertApplyGwTransBo bo) {
//        if(bo.getSftpModel()){
//            String interfaceId=String.format(INTERFACE_ID,bo.getBank().toLowerCase());
//            //根据bo信息调文件网关进行下载
//            FileGwTransferReq compensatoryReq = new FileGwTransferReq();
//            Map<String, Object> compensatoryMap = new HashMap();
//            compensatoryReq.setBizSerial(UuidUtils.getUuid());
//            compensatoryMap.put("lendApplyNo",bo.getLendApplyNo());
//            compensatoryMap.put("loanReceiptNo",bo.getLoanReceiptNo());
//            compensatoryMap.put("voucherType",bo.getStatusType().name());
//            compensatoryMap.put("orderNo", bo.getOrderNo());
//            compensatoryReq.setExtField(compensatoryMap);
//            compensatoryReq.setInterfaceId(interfaceId);
//            //放款凭证 路径为/czb/11009/yyyyMMdd/loanproof_lendApplyNo.pdf
//            //结清凭证 路径为/czb/11007/yyyyMMdd/payoffproof_lendApplyNo.pdf
//            String path = "";
//            if (bo.getStatusType() == CommonProofEnum.LOAN) {
//                path = "/czb/11009/" + bo.getCertDate() + "/loanproof_" + bo.getLendApplyNo() + ".pdf";
//            } else if (bo.getStatusType() == CommonProofEnum.SETTLE) {
//                path = "/czb/11007/" + bo.getCertDate() + "/payoffproof_" + bo.getLendApplyNo() + ".pdf";
//            }
//            compensatoryReq.setSrcPath(path);
//            FileGwTransferResp fileGwTransferResp= fileGwTransferAdapter.transfer(compensatoryReq);
//            return fileGwTransferResp;
//        }
//        return null;
//    }
//}
