package cn.caijiajia.channelcore.entity.webvo.defaults.credit;

import com.google.common.collect.Lists;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;

import java.util.List;
import java.util.Map;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("联系信息")
public class ContactInfoReq {

    /**
     * 亲密联系人电话
     */
    @ApiModelProperty("亲密联系人电话")
    private String closeMobile;//user_apply_info

    /**
     * 亲密联系人姓名
     */
    @ApiModelProperty("亲密联系人姓名")
    private String closeName;//user_apply_info

    /**
     * 一般联系人电话
     */
    @ApiModelProperty("一般联系人电话")
    private String commonMobile;//user_apply_info

    /**
     * 一般联系人姓名
     */
    @ApiModelProperty("一般联系人姓名")
    private String commonName;//user_apply_info

    /**
     * 新增第一第二第三第四联系人
     */

    @ApiModelProperty("第一联系人号码")
    private String contactNbrFst;

    @ApiModelProperty("第一联系人姓名")
    private String contactNameFst;

    @ApiModelProperty("第一联系人关系")
    private String contactRelFst;

    @ApiModelProperty("第二联系人号码")
    private String contactNbrSec;

    @ApiModelProperty("第二联系人姓名")
    private String contactNameSec;

    @ApiModelProperty("第二联系人关系")
    private String contactRelSec;

    @ApiModelProperty("第三联系人号码")
    private String contactNbrThd;

    @ApiModelProperty("第三联系人姓名")
    private String contactNameThd;

    @ApiModelProperty("第三联系人关系")
    private String contactRelThd;

    @ApiModelProperty("第四联系人号码")
    private String contactNbrFor;

    @ApiModelProperty("第四联系人姓名")
    private String contactNameFor;

    @ApiModelProperty("第四联系人关系")
    private String contactRelFor;

    /**
     * 第一第二第三第四联系人信息获取方式,
     * R：通讯录读取
     * O：非通讯录读取
     */
    @ApiModelProperty("第一联系人获取方式")
    private String infoTypeFst;

    @ApiModelProperty("第二联系人获取方式")
    private String infoTypeSec;

    @ApiModelProperty("第三联系人获取方式")
    private String infoTypeThd;

    @ApiModelProperty("第四联系人获取方式")
    private String infoTypeFor;

    /**
     * 用户通讯录信息
     */
    @ApiModelProperty("用户通讯录信息")
    private List<UserContactReq> userContactBOList;//creditdata

    /**
     * 短信记录
     */
    @ApiModelProperty("短信记录")
    private List<SmsLogReq> smsLogBOList;

    /**
     * 运营商报告:2个entry
     * (1)"originalReport"->原始数据,如通话详单
     * (2)"analysisReport"->统计数据
     *
     */
    @ApiModelProperty("运营商报告")
    private Map<String, Object> operatorReport;//creditdata S3

    /**
     * 设备通话记录
     */
    @ApiModelProperty("设备通话记录")
    private List<DeviceDaqCallReq> deviceDaqCalls;

    @ApiModelProperty("通话报告运营商")
    private String supplier;

    @ApiModelProperty("其他联系人姓名和手机号码")
    private List<OtherContractReq> otherContactList;

    /**
     * 联系人是否手填：true,手填
     */
    private Boolean isHandToFill;

    private Boolean closeNameIsHandToFill;

    private Boolean commonNameIsHandToFill;

    /**
     * 是否有通讯录明细
     */
    private Boolean isHasContactsDetails;

    /**
     * 通讯录个数（没有采集到个数，会传0过来）
     */
    private Integer contactsCount;

    public List<String> getContactMobileList(){
        List<String> mobileList = Lists.newArrayList();
        if(StringUtils.isNotBlank(closeMobile)){
            mobileList.add(closeMobile);
        }
        if(StringUtils.isNotBlank(commonMobile)){
            mobileList.add(commonMobile);
        }
//        if(StringUtils.isNotBlank(contactNbrFst)){
//            mobileList.add(contactNbrFst);
//        }
//        if(StringUtils.isNotBlank(contactNbrSec)){
//            mobileList.add(contactNbrSec);
//        }
//        if(StringUtils.isNotBlank(contactNbrThd)){
//            mobileList.add(contactNbrThd);
//        }
//        if(StringUtils.isNotBlank(contactNbrFor)){
//            mobileList.add(contactNbrFor);
//        }
//        if(CollectionUtils.isNotEmpty(otherContactList)){
//            otherContactList.stream().filter(c -> mobileList.add(c.getPhone()));
//        }
        return mobileList;
    }

    public List<String> getContactNameList(){
        List<String> nameList = Lists.newArrayList();
        if(StringUtils.isNotBlank(closeName)){
            nameList.add(closeName);
        }
        if(StringUtils.isNotBlank(commonName)){
            nameList.add(commonName);
        }
//        if(StringUtils.isNotBlank(contactNameFst)){
//            nameList.add(contactNameFst);
//        }
//        if(StringUtils.isNotBlank(contactNameSec)){
//            nameList.add(contactNameSec);
//        }
//        if(StringUtils.isNotBlank(contactNameThd)){
//            nameList.add(contactNameThd);
//        }
//        if(StringUtils.isNotBlank(contactNameFor)){
//            nameList.add(contactNameFor);
//        }
//        if(CollectionUtils.isNotEmpty(otherContactList)){
//            otherContactList.stream().filter(c -> nameList.add(c.getName()));
//        }
        return nameList;
    }

}