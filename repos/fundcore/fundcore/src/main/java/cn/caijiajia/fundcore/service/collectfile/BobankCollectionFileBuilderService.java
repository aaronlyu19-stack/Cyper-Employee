package cn.caijiajia.fundcore.service.collectfile;

import cn.caijiajia.filegw.common.req.SubFileTransferReq;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class BobankCollectionFileBuilderService implements ICollectionFileBuilderService {

    @Override
    public List<SubFileTransferReq> builder(LendTransBo lendTransBo, JSONObject extraParam) {

        // 文件名称    stageOrder__bizSupport__idNo
        extraParam.put("fileName", lendTransBo.getLendForm().getStageOrderNo() + "__" + lendTransBo.getBizSupport().name() + "__" + lendTransBo.getLendForm().getIdNo());

        List<SubFileTransferReq> subFileTransferReqs = Lists.newArrayList();

        Map<String, String> imagesFile = lendTransBo.getImagesFile();
        if (BizSupportEnum.CREDIT.equals(lendTransBo.getBizSupport())) {
            // 授信、身份证正反面，人脸活体1张，协议
            for (Map.Entry<String, String> file : imagesFile.entrySet()) {
                if (file.getKey().equals("bucketName")) {
                    continue;
                }

                String bucket;
                String s3Path;
                // 目标文件名称
                if ("bobank_rhzxsqxy".equals(file.getKey())) {
                    // 人行征信授权书
                    String value = file.getValue();
                    JSONObject jsonObject = JSONObject.parseObject(value);
                    s3Path = jsonObject.getString("s3Path");
                    bucket = jsonObject.getString("s3Bucket");
                    SubFileTransferReq req = SubFileTransferReq.builder()
                            .s3Bucket(bucket)
                            .srcFileId(s3Path)
                            .dstFileName("creditauth-01.pdf").build();
                    subFileTransferReqs.add(req);
                }

                if ("bobank_sxht".equals(file.getKey())) {
                    // 授信合同
                    String value = file.getValue();
                    JSONObject jsonObject = JSONObject.parseObject(value);
                    s3Path = jsonObject.getString("s3Path");
                    bucket = jsonObject.getString("s3Bucket");
                    SubFileTransferReq req = SubFileTransferReq.builder()
                            .s3Bucket(bucket)
                            .srcFileId(s3Path)
                            .dstFileName("creditinfo-01.pdf").build();
                    subFileTransferReqs.add(req);
                }

                if ("bobank_sfzxsqxy".equals(file.getKey())) {
                    // 信息使用授权书(dataauth-01.pdf)
                    String value = file.getValue();
                    JSONObject jsonObject = JSONObject.parseObject(value);
                    s3Path = jsonObject.getString("s3Path");
                    bucket = jsonObject.getString("s3Bucket");
                    SubFileTransferReq req = SubFileTransferReq.builder()
                            .s3Bucket(bucket)
                            .srcFileId(s3Path)
                            .dstFileName("dataauth-01.pdf").build();
                    subFileTransferReqs.add(req);
                }

                if ("idCardFont".equals(file.getKey())) {
                    // 身份正正面
                    SubFileTransferReq req = SubFileTransferReq.builder()
                            .s3Bucket(lendTransBo.getImageBucket())
                            .srcFileId(file.getValue())
                            .dstFileName("idcard-01.jpg").build();
                    subFileTransferReqs.add(req);
                }
                if ("idCardBack".equals(file.getKey())) {
                    // 身份正反面
                    SubFileTransferReq req = SubFileTransferReq.builder()
                            .s3Bucket(lendTransBo.getImageBucket())
                            .srcFileId(file.getValue())
                            .dstFileName("idcard-02.jpg").build();
                    subFileTransferReqs.add(req);
                }
                if ("livePhoto1".equals(file.getKey())) {
                    // 活体照
                    SubFileTransferReq req = SubFileTransferReq.builder()
                            .s3Bucket(lendTransBo.getImageBucket())
                            .srcFileId(file.getValue())
                            .dstFileName("face-01.jpg").build();
                    subFileTransferReqs.add(req);
                }

            }
        } else if (BizSupportEnum.LEND.equals(lendTransBo.getBizSupport())) {
            // 放款
            for (Map.Entry<String, String> file : imagesFile.entrySet()) {
                if (file.getKey().equals("bucketName")) {
                    continue;
                }

                String bucket;
                String s3Path;
                // 目标文件名称
                if ("bobank_jkht".equals(file.getKey())) {
                    // 借款合同
                    String value = file.getValue();
                    JSONObject jsonObject = JSONObject.parseObject(value);
                    s3Path = jsonObject.getString("s3Path");
                    bucket = jsonObject.getString("s3Bucket");

                    SubFileTransferReq req = SubFileTransferReq.builder()
                            .s3Bucket(bucket)
                            .srcFileId(s3Path)
                            .dstFileName("loaninfo-01.pdf").build();
                    subFileTransferReqs.add(req);
                }
                if ("bobank_wtdksqs".equals(file.getKey())) {
                    // 委托代扣授权书
                    String value = file.getValue();
                    JSONObject jsonObject = JSONObject.parseObject(value);
                    s3Path = jsonObject.getString("s3Path");
                    bucket = jsonObject.getString("s3Bucket");

                    SubFileTransferReq req = SubFileTransferReq.builder()
                            .s3Bucket(bucket)
                            .srcFileId(s3Path)
                            .dstFileName("dataauth-01.pdf").build();
                    subFileTransferReqs.add(req);
                }
            }
        }

        if (CollectionUtils.isEmpty(subFileTransferReqs)) {
            // 构建待上传文件失败
            throw new CjjServerException(ErrorResponse.REQ_PARAM_ERROR_CODE, ErrorResponse.REQ_PARAM_ERROR_MSG);
        }
        return subFileTransferReqs;
    }
}
