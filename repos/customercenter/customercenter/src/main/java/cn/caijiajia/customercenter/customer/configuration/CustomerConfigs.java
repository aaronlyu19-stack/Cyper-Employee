package cn.caijiajia.customercenter.customer.configuration;

import cn.caijiajia.confplus.starter.annotation.AppConf;
import cn.caijiajia.confplus.starter.annotation.ConfElement;
import cn.caijiajia.customercenter.customer.bo.CardRealNameQueryConfig;
import cn.caijiajia.customercenter.customer.bo.CustomerAddressParserConfig;
import cn.caijiajia.customercenter.customer.bo.ImageQueryConfig;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.Getter;
import org.apache.commons.compress.utils.Sets;

import java.util.*;

/**
 * 客户中心conplus配置
 *
 * @author 黄士民
 * @date 2024/5/14 21:03
 */
@AppConf
@Getter
public class CustomerConfigs {

    @ConfElement(name = "customercenter_area_prefix_list")
    private List<String> areaPrefixList = new ArrayList<>();
    {
        areaPrefixList.add("+86");
    }

    /**
     * 号码服务，判断是电话号码的正则表达式
     */
    @ConfElement(name = "customercenter_phone_regex")
    private String phoneRegex = "[\\d- ]+";
    /**
     * 号码服务，电话号码加解密key
     */
    @Getter
    @ConfElement(name = "personas_contact_des_key")
    private String contactDesKey;
    /**
     * 用户地址解析配置
     */
    @ConfElement(name = "customercenter_customer_address_parser_config")
    private CustomerAddressParserConfig customerAddressParserConfig = new CustomerAddressParserConfig();


    /**
     * 姓名的敏感词
     */
    @ConfElement(name = "customercenter_sensitive_name")
    private Map<String, List<String>> sensitiveNames = Maps.newHashMap();

    /**
     * 请求数据的模板校验配置
     * {
     *   "CustomerCreateReq": {
     *     "fieldNameAndTemplateCodeMap": {
     *       "gender": {
     *         "type": "BASIC",
     *         "code": "gender"
     *       }
     *     }
     *   }
     * }
     * key：请求的数据简单类名称
     * value：模板校验配置（类字段和模板类型及编码的对应关系）
     */
    @ConfElement(name = "customercenter_template_verify_configs")
    private Map<String, CustomerTemplateVerifyConfig> templateVerifyConfigs = Maps.newHashMap();



    /**
     * 需要隔离的渠道
     */
    @ConfElement(name = "customer_need_data_isolation_channels")
    private List<String> needDataIsolationChannels = new ArrayList<>();

    /**
     * 客户中心用户职业信息映射
     */
    @ConfElement(name = "customercenter_occupation_info_mapper")
    private Map<String, String> customerOccupationInfoMapper = new HashMap<>(0);

    /**
     * 身份证有效期验证需提前验证的天数
     */
    @ConfElement(name = "customercenter_id_card_check_config")
    private int idCardCheckConfig = 15;

    /**
     * 身份证有效期验证
     */
    @ConfElement(name = "customercenter_lbs_province_conf")
    private List<String> lbsProvinceList = Lists.newArrayList("山东", "江苏", "上海", "浙江", "安徽", "福建", "江西", "广东", "广西", "海南", "河南", "湖南", "湖北", "北京", "天津", "河北", "山西", "内蒙古", "宁夏", "青海", "陕西", "甘肃", "新疆", "四川", "贵州", "云南", "重庆", "西藏", "辽宁", "吉林", "黑龙江", "anhui", "beijing", "chongqing", "fujian", "gansu", "guangdong", "guangxi", "guizhou", "hainan", "hebei", "heilongjiang", "henan", "hubei", "hunan", "jiangsu", "jiangxi", "jilin", "liaoning", "innermongol", "ningxia", "qinghai", "shandong", "shaanxi", "shanxi", "shanghai", "sichuan", "tianjin", "tibet", "sinkiang", "yunnan", "zhejiang");

    /**
     * 公司名称敏感词列表
     */
    @ConfElement(name = "customer_company_sensitive_word_list")
    private List<String> companySensitiveWordList = Lists.newArrayList("公安局", "刑侦", "消防队", "派出所", "社区保安队", "治安联防", "执法局", "执法大队", "交警", "出入境管理局", "出入境检验疫局", "出入境服务中心", "社保联防", "社会治安综合治理工作站", "巡警大队", "民警", "警训队", "联防队", "保安协管大队", "治安管理站", "警务室", "联防大队", "公安处", "警务站", "综治工作中心", "巡查队", "交通警察", "拘留所", "治安管理办公室", "安全监察", "城管", "监狱", "检察院", "信访办公室", "司法鉴定局", "反贪局", "检查室", "海事局", "法院", "法庭", "仲裁院");

    /**
     * 职业信息列表
     */
    @ConfElement(name = "customer_occupation_info")
    private Map<String, String> occupationInfo = Maps.newHashMap();

    /**
     * 合法姓氏列表
     */
    @ConfElement(name = "customer_valid_last_name")
    private List<String> validLastNameList = new ArrayList<>();

    /**
     * 提审状态魔方取数key
     */
    @ConfElement(name = "customer_user_audit_status_info")
    public String userAuditStatusInfo = "r_hbapplycollector_r_getUserAuditStatusInfo_API";

    /**
     * 邮箱格式校验规则配置
     */
    @ConfElement(name = "customer_mail_rule_config_map")
    public Map<String, MailRulesConfig> mailRules = Maps.newHashMap();

    /**
     * 过滤特殊字符和表情unicode列表
     */
    @ConfElement(name = "customer_filter_codepoint_list")
    private Map<String, List<String>> codePointList;

    /**
     * 账户数据清除白名单
     */
    @ConfElement(name = "testbeacon_account_cleaning_list")
    private List<String> safeIdList = org.apache.commons.compress.utils.Lists.newArrayList();

    /**
     * 身份证有效期至需要转换为长期的数据
     */
    @ConfElement(name = "customer_certificate_valid_to_long_term_list")
    private HashSet<String> certificateValidToLongTermList = Sets.newHashSet("9999.12.31","9999.01.01","2999.12.31","2999.01.01","2099.01.01","2099.12.31");

    /**
     * 号码服务信息修复开关
     */
    @ConfElement(name = "customer_fix_contact_collection_switch")
    private int fixContactCollectionSwitch = 1;

    /**
     * 新地址解析开关: 0关闭，1 开启对比，2 开启对比并覆盖旧地址 3 替换旧地址
     */
    @ConfElement(name = "customer_new_address_parse_switch")
    private int newAddressParseSwitch = 0;

    /**
     * 客户数据异常检查配置
     */
    @ConfElement(name = "customer_data_check_config")
    private CustomerDataCheckConfig customerDataCheckConfig = new CustomerDataCheckConfig();



    /**
     * 为避免一个身份证创建多个实名客户，客户创建按照身份证号码校验待实名时间范围（分钟）
     */
    @ConfElement(name = "customer_create_before_time_verify")
    private int customerCreateBeforeTimeVerify = 60;



    /**
     * 客户中心影像修复配置
     */
    @ConfElement(name = "customer_fix_img_config")
    private ImageQueryConfig customerImageConfig = new ImageQueryConfig();


    /**
     * 客户中心卡实名迁移配置
     */
    @ConfElement(name = "customer_card_real_name_fix_config")
    private CardRealNameQueryConfig cardRealNameQueryConfig = new CardRealNameQueryConfig();

    /**
     * 补件数值覆盖开关
     */
    @ConfElement(name = "customer_update_info_change_switch")
    private int updateInfoChangeSwitch = 0;

}