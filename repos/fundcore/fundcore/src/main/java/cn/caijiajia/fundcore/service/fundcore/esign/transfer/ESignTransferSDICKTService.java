package cn.caijiajia.fundcore.service.fundcore.esign.transfer;

import cn.caijiajia.fundcore.bo.common.FileTransferNode;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.feign.obtiandata.resp.user.UserApplyInfoResp;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.user.ObtainUserInfoService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.UUID;

/**
 * 文件传输-esign
 *
 * @Author wangjingyuan
 * @Date 2019-06-22 17:28
 * @Version 1.0
 **/
@Slf4j
@Service
public class ESignTransferSDICKTService {

    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private ObtainUserInfoService obtainUserInfoService;

    private static final String FILEGWTRANSFERID = "u.sdictktrust.dkht.file";
    private static final String S3_PATH_ONE = "esign/guotou_dkht/";
    private static final String S3_PATH_TWO = "esign/guotou1_dkht/";

    /**
     * 封装传输Node
     *
     * @param lendTransBo
     * @return
     */
    public FileTransferNode transfer(LendTransBo lendTransBo) {
        String bank = lendTransBo.getBank();
        String orderNo = lendTransBo.getLendForm().getStageOrderNo();
        // 查询订单信息
        StageOrder order = stageOrderService.getStageOrderByStageOrderNo(orderNo);
        UserApplyInfoResp userApplyInfoResp = obtainUserInfoService.getUserInfo(order.getUid());

        // 文件网关ID
        Map<String, Object> exts = Maps.newHashMap();
        exts.put("fileNo", order.getTransSerial());
        exts.put("execDt", DateUtils.dateToString(order.getBizDate(), DateStyle.YYYYMMDD));
        exts.put("cashDate", DateUtils.dateToString(order.getBizDate(), DateStyle.YYYYMMDD));
        exts.put("idNo", userApplyInfoResp.getIdentificationNo());
        exts.put("stageOrderNo", order.getStageOrderNo());
        exts.put("date", DateUtils.dateToString(order.getBizDate(), DateStyle.YYYY_MM_DD));
        // 添加默认配置
        String path = order.getAssetId().equals("SDICTKTRUST") ? S3_PATH_ONE : S3_PATH_TWO + orderNo + ".pdf";
        FileTransferNode fileTransferNode = FileTransferNode.builder()
                .bizSerial(UUID.randomUUID().toString().replaceAll("-", ""))
                .interfaceId(FILEGWTRANSFERID)
                .fileName(path)
                .ext(exts)
                .build();

        // 将合同信息存入到待传输列表中
        String contractName = order.getTransSerial() + ".pdf";
        if (lendTransBo.getContractNames() == null) {
            lendTransBo.setContractNames(Lists.newArrayList(contractName));
        } else {
            if (!lendTransBo.getContractNames().contains(contractName)) {
                lendTransBo.getContractNames().add(contractName);
            }
        }
        return fileTransferNode;
    }


}
