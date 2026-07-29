package cn.caijiajia.channelcore.entity.mqdto;

import cn.caijiajia.applycenter.common.constant.ApplyEducationEnum;
import cn.caijiajia.applycenter.common.constant.ApplyMarriageEnum;
import cn.caijiajia.channelcore.entity.RabbitRequestBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.ImageInfoReq;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.SmsLogReq;
import com.alibaba.fastjson.JSONObject;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * <strong>H5授信提交消息</strong>
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class H5CreditApplyRequest extends RabbitRequestBody {
    private static final long serialVersionUID = 1226429091403009998L;

    private String uid;

    private Boolean async;

    private String lawId;

    private String channel;

    private String applyChannel;

    private String appName;

    private String apiChannel;

    private String applyTemplate;

    private String mobile;

    private ApplyInfoBO applyInfoBO;

    private JSONObject extend;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UserBaseInfoBO {

        private String auditMobile;

        private String companyName;

        private ApplyEducationEnum educationEnum;

        private String identificationNo;

        private ApplyMarriageEnum marriageEnum;

        private String mobile;

        private String name;

        private String workType;

    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ApplyInfoBO {

        private ContactInfoBO contactInfoBO;

        private FaceInfoBo faceInfoBo;

        private IdentificationInfoBO identificationInfoBO;

        private LbsInfoBO lbsInfoBO;

        private UserBaseInfoBO userBaseInfoBO;

    }


    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ContactInfoBO {

        private String closeMobile;

        private String closeName;

        private Boolean closeNameIsHandToFill;

        private String commonMobile;

        private String commonName;

        private Boolean commonNameIsHandToFill;

        private String contactNameFst;

        private String contactNameSec;

        private String contactNbrFst;

        private String contactNbrSec;

        private String contactRelFst;

        private String contactRelSec;

        private String infoTypeFst;

        private String infoTypeSec;

        private Boolean isHandToFill;

        private Boolean isHasContactsDetails;

        private List<SmsLogReq> smsLogBOList;


    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class FaceInfoBo {
        private ImageInfoReq facePhoto;

        private ImageInfoReq photo1;

        private ImageInfoReq photo2;

        private ImageInfoReq photo3;

        private ImageInfoReq photo4;

        private String supplier;


    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class IdentificationInfoBO {

        private ImageInfoReq idCardBack;

        private ImageInfoReq idCardFront;

        private String idCardSupplier;

        private String identificationAddress;

        private String identificationNo;

        private String issueGroup;

        private String name;

        private Boolean nameModified;

        private String nation;

        private String validDate;

    }


    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class LbsInfoBO {

        private String meridian;

        private String parallel;

        private String province;

        private String city;

        private String countryTown;

        private String ip;

        private String detailAddress;
    }


}
