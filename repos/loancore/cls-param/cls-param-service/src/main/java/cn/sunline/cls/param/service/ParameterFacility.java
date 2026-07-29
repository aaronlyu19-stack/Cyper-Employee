package cn.sunline.cls.param.service;

import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.sunline.cls.param.api.UnifiedParameterService;
import cn.sunline.cls.param.bpm.BpmProductGroupProvider;
import cn.sunline.cls.param.bpm.BpmProductProvider;
import cn.sunline.cls.param.bpm.BpmProductSubProvider;
import cn.sunline.cls.param.bpm.entity.BpmProduct;
import cn.sunline.cls.param.bpm.entity.BpmProductGroup;
import cn.sunline.cls.param.bpm.entity.BpmProductSub;
import cn.sunline.cls.param.def.Product;
import cn.sunline.cls.param.def.ProductGroup;
import cn.sunline.cls.param.def.ProductSub;
import cn.sunline.cls.param.def.UnifiedParameter;
import cn.sunline.cls.param.enums.ApprovalStatus;
import cn.sunline.cls.param.facility.BpmProcessFacility;
import cn.sunline.cls.param.facility.ProcessData;
import cn.sunline.cls.param.facility.ProcessDataReq;
import cn.sunline.cls.param.infrastructure.shared.enums.OptTypeDef;
import cn.sunline.common.KC;
import cn.sunline.common.exception.ProcessException;
import com.thoughtworks.xstream.XStream;
import com.thoughtworks.xstream.io.xml.DomDriver;
import com.thoughtworks.xstream.mapper.MapperWrapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.io.Serializable;
import java.util.*;
import java.util.Map.Entry;

@Component
public class ParameterFacility {

    private Logger logger = LoggerFactory.getLogger(getClass());

    @Resource(name = "unifiedParameterServiceImpl")
    private UnifiedParameterService unifiedParameterService;

    @Value("${caijiajia.bpm.duedays:30}")
    private int duedays ;

    @Value("#{'${caijiajia.bpm.checkParams}'.split(',')}")
    private  List<String> checkParams;

    @Value("${caijiajia.bpm.enable:false}")
    private boolean bpmEnable;

    public static final String GLOBAL_KEY = "*";

    @Autowired
    private ParameterConfplusPusher confPlusPusher;

    @Value("${confplus.flag:false} ")
    private Boolean confplusEnable;

    public static final String COLON=":";

    @Autowired
    BpmProductProvider bpmProductProvider;

    @Autowired
    BpmProductSubProvider bpmProductSubProvider;

    @Autowired
    BpmProductGroupProvider bpmProductGroupProvider;

    @Autowired
    private BpmProcessFacility bpmProcessFacility ;

    /**
     * xstream对象. xstream是线程安全的
     */
    private XStream xstream = new XStream(new DomDriver()) {
        // 目的是为了忽略不存在的字段，这种情况在参数结构变动经常发生
        @Override
        protected MapperWrapper wrapMapper(MapperWrapper next) {
            return new MapperWrapper(next) {
                @Override
                public boolean shouldSerializeMember(@SuppressWarnings("rawtypes") Class definedIn, String fieldName) {
                    return definedIn != Object.class ? super.shouldSerializeMember(definedIn, fieldName) : false;
                }

            };
        }
    };

    /**
     * 取单个参数
     *
     * @param key
     * @param paramClazz
     * @return
     */
    public <T> T retrieveParameterObject(String key, Class<T> paramClazz) {
        return retrieveParameterObject(key, paramClazz.getCanonicalName());
    }

    @SuppressWarnings("unchecked")
    public <T extends Serializable> T retrieveParameterObject(String key, String paramClazzName) {
        logger.info("获取参数Key[{}],Class[{}].", key, paramClazzName);
        UnifiedParameter param = unifiedParameterService.retrieveParameter(key, paramClazzName,false);
        if (param != null) {
            logger.trace("获取参数为:{}", param.getParameterXML());
            return (T) xstream.fromXML(param.getParameterXML());
        }
        return null;
    }

    public <T extends Serializable> Map<String, T> retrieveParameterObject(Class<T> paramClazz) {
        return retrieveParameterObject(paramClazz.getCanonicalName());
    }

    @SuppressWarnings("unchecked")
    public <T extends Serializable> Map<String, T> retrieveParameterObject(String paramClazzName) {
        logger.info("获取参数集合Class[{}].", paramClazzName);
        Map<String, UnifiedParameter> params = unifiedParameterService.retrieveParameter(paramClazzName,false);
        Map<String, T> result = new HashMap<String, T>();
        logger.debug("获取参数共{}条.", result.size());
        for (Entry<String, UnifiedParameter> entry : params.entrySet()) {
            String content = entry.getValue().getParameterXML();
            logger.debug(content);
            T param = (T) xstream.fromXML(content);
            result.put(entry.getKey(), param);
        }
        return result;
    }

    public <T> List<T> retrieveParameterObjectList(Class<T> clazz) {
        return retrieveParameterObjectList(clazz.getCanonicalName());
    }

    @SuppressWarnings("unchecked")
    public <T> List<T> retrieveParameterObjectList(String paramClazzName) {
        logger.info("获取参数集合Class[{}].", paramClazzName);
        List<UnifiedParameter> params = unifiedParameterService.retrieveParameterList(paramClazzName,false);
        logger.debug("获取参数共{}条.", params.size());
        List<T> result = new ArrayList<T>();
        for (UnifiedParameter param : params) {
            String content = param.getParameterXML();
            T object = (T) xstream.fromXML(content);
            result.add(object);
        }
        return result;
    }


    /**
     * @return
     * @exception
     * @author zzq
     * @date 2020/7/3 4:03 下午
     * <p>
     *  修改:  把旧的数据查询出来，审批状态， orderNo 放入xml结构体中， 新老数据放入bpm_process 表
     * </p>
     */
    @Transactional
    public <T> String updateParameterObject(String key, String paramName, T obj,Boolean... approval) throws ProcessException {
        String orderNo = null;
        // 优先检查参数管控
        if (key == null) {
            key = GLOBAL_KEY;
        }
        Boolean b = true;
        if(approval.length > 0){
           b = approval[0];
        }
        if (b && checkParam(obj.getClass().getCanonicalName(),OptTypeDef.U)){
            Object ob = this.retrieveParameterObject(key, obj.getClass());
            // 判断当前参数是否正在审批中
            this.allowProcess(ob);
            try {
                orderNo = approval(
                            obj.getClass(),
                            obj,
                            ob,
                            OptTypeDef.U);
                if (ob instanceof ProductGroup) {
                    logger.info("Set approvalStatus:[{}]", ApprovalStatus.I);
                    ((ProductGroup) ob).setApprovalStatus(ApprovalStatus.I);
                    ((ProductGroup) ob).setOrderNo(orderNo);
                    paramName = ((ProductGroup) ob).getProductGroupName();
                }else if(ob instanceof Product) {
                    logger.info("Set approvalStatus:[{}]", ApprovalStatus.I);
                    ((Product) ob).setApprovalStatus(ApprovalStatus.I);
                    ((Product) ob).setOrderNo(orderNo);
                    paramName = ((Product) ob).getProductName();
                }else if (ob instanceof  ProductSub) {
                    logger.info("Set approvalStatus:[{}]", ApprovalStatus.I);
                    ((ProductSub) ob).setApprovalStatus(ApprovalStatus.I);
                    ((ProductSub) ob).setOrderNo(orderNo);
                    paramName = ((ProductSub) ob).getProductSubName();
                }else {
                   logger.error("未知异常");
                   throw new CjjClientException(422, "未知异常");
                }
            } catch (Exception e) {
                logger.error("Call bpm failed!", e);
                throw  new ProcessException("Call bpm failed!", e);
            }
            logger.info("Parameter class type is: [{}], need to go for approval", obj.getClass().toString());
            UnifiedParameter paramter = new UnifiedParameter();
            paramter.setParameterXML(xstream.toXML(ob));
            paramter.setVersion(1);
            unifiedParameterService.persistParameter(ob.getClass().getCanonicalName(), key, paramName, paramter);
        }else {
            // 不走审批默认审批通过
            this.allowProcess(obj);
            if (obj instanceof ProductGroup) {
                logger.info("Set approvalStatus:[{}]", ApprovalStatus.S);
                ((ProductGroup) obj).setApprovalStatus(ApprovalStatus.S);
                paramName = ((ProductGroup) obj).getProductGroupName();
            }else if(obj instanceof Product) {
                logger.info("Set approvalStatus:[{}]", ApprovalStatus.S);
                ((Product) obj).setApprovalStatus(ApprovalStatus.S);
                paramName = ((Product) obj).getProductName();
            }else if (obj instanceof  ProductSub) {
                logger.info("Set approvalStatus:[{}]", ApprovalStatus.S);
                ((ProductSub) obj).setApprovalStatus(ApprovalStatus.S);
                paramName = ((ProductSub) obj).getProductSubName();
            }else {
                logger.info("不是产品工厂的产品");
            }
            UnifiedParameter paramter = new UnifiedParameter();
            paramter.setParameterXML(xstream.toXML(obj));
            paramter.setVersion(1);
            unifiedParameterService.persistParameter(obj.getClass().getCanonicalName(), key, paramName, paramter);
            logger.info("没有经过审批添加了paramter[{}],key[{}]",paramter,key);

            if(confplusEnable) {
                confPlusPusher.mergeProductParam(key, obj.getClass().getCanonicalName(), paramter.getParameterXML());
                logger.info("修改操作，已推送参数至confPlus,key[{}],Class[{}]", key, obj.getClass().getCanonicalName());
            }
        }
        return orderNo;
    }



    /**
     * @return 审批单号
     * @exception
     * @author zzq
     * @date 2020/7/3 3:36 下午
     * <p>
     *     新增： 直接把新的数据入库，把审批状态， orderNo xml结构体中，审批相关信息入bpm_process 表
     * </p>
     */
    @Transactional
    public String  addNewParameter(String key, String paramName, Object obj) throws ProcessException {
           String orderNo = null;
        // 优先检查参数管控
        if (key == null) {
            key = GLOBAL_KEY;
        }
        // 检查参数是否需要审批, 如果需要审批，审批通过之后推送confplus ，如果不需要审批，直接新增到数据库，推送到confplus
        if (checkParam(obj.getClass().getCanonicalName(),OptTypeDef.C)) {
            logger.info("Parameter class type is: [{}], need to go for approval", obj.getClass());
            try {
               orderNo = approval(
                        obj.getClass(),
                        obj,
                        null,
                        OptTypeDef.C);
                if (obj instanceof ProductGroup) {
                    logger.info("Set approvalStatus:[{}]", ApprovalStatus.I);
                    ((ProductGroup) obj).setApprovalStatus(ApprovalStatus.I);
                    ((ProductGroup) obj).setOrderNo(orderNo);
                }else if(obj instanceof Product) {
                    logger.info("Set approvalStatus:[{}]", ApprovalStatus.I);
                    ((Product) obj).setApprovalStatus(ApprovalStatus.I);
                    ((Product) obj).setOrderNo(orderNo);
                }else if (obj instanceof  ProductSub) {
                    logger.info("Set approvalStatus:[{}]", ApprovalStatus.I);
                    ((ProductSub) obj).setApprovalStatus(ApprovalStatus.I);
                    ((ProductSub) obj).setOrderNo(orderNo);
                }else {
                    logger.error("未知异常");
                    throw new CjjClientException(422, "未知异常");
                }
            } catch (Exception e) {
                logger.error("call bpm failed!", e);
                throw  new ProcessException("call bpm failed!", e);
            }

            logger.info("Parameter class type is: [{}], no need to go for approval", obj.getClass());
            UnifiedParameter paramter = new UnifiedParameter();
            paramter.setParameterXML(xstream.toXML(obj));
            paramter.setVersion(1);
            unifiedParameterService.addParameter(obj.getClass().getCanonicalName(), key, paramName, paramter);
        } else {
            // 不走审批默认审批通过
            if (obj instanceof ProductGroup) {
                logger.info("Set approvalStatus:[{}]", ApprovalStatus.S);
                ((ProductGroup) obj).setApprovalStatus(ApprovalStatus.S);
            }else if(obj instanceof Product) {
                logger.info("Set approvalStatus:[{}]", ApprovalStatus.S);
                ((Product) obj).setApprovalStatus(ApprovalStatus.S);
            }else if (obj instanceof  ProductSub) {
                logger.info("Set approvalStatus:[{}]", ApprovalStatus.S);
                ((ProductSub) obj).setApprovalStatus(ApprovalStatus.S);
            }else {
                logger.info("不是产品工厂的产品");
            }
            logger.info("Parameter class type is: [{}], no need to go for approval", obj.getClass());
            UnifiedParameter paramter = new UnifiedParameter();
            paramter.setParameterXML(xstream.toXML(obj));
            paramter.setVersion(1);
            unifiedParameterService.addParameter(obj.getClass().getCanonicalName(), key, paramName, paramter);
            logger.info("没有经过审批添加了paramter[{}],key[{}]",paramter,key);

            //推送参数修改到confplus
            if(confplusEnable) {
                confPlusPusher.mergeProductParam(key, obj.getClass().getCanonicalName(), paramter.getParameterXML());
                logger.info("新增操作，已推送参数至confPlus,key[{}],Class[{}]", key, obj.getClass().getCanonicalName());
            }
        }

        return orderNo;
    }
    

    /**
     * @return orderNo 订单号
     * @exception
     * @author zzq
     * @date 2020/5/25 11:17 上午
     * <p>
     *     审批
     * </p>
     */
    private <T> String  approval(  Class<T> clazz,
                                Object newParam,
                                Object oldParam,
                                OptTypeDef optTypeDef ) throws  Exception {

        ProcessData processData = this.buildProcessData(newParam, oldParam, optTypeDef);
        ProcessDataReq processDataReq = null;

        String newParamJson = KC.json.serializerNoType(newParam);
        String oldParamJson = KC.json.serializerNoType(oldParam);

        String processKey = null;
        if (ProductGroup.class.equals(clazz)){
            processKey = "productGroup";
            processDataReq = this.buildProcessDataReq(processData, optTypeDef,"产品组");
        } else if (Product.class.equals(clazz)){
            processKey = "product";
            processDataReq = this.buildProcessDataReq(processData, optTypeDef,"产品");
        } else if (ProductSub.class.equals(clazz)){
            processKey = "subProduct";
            processDataReq = this.buildProcessDataReq(processData, optTypeDef,"子产品");
        }else {
            logger.error("Current approval only suppert [ProductGroup,Product,ProductSub]");
        }
        return   bpmProcessFacility.startProcess(
                        processKey, processData,
                        processDataReq,
                        newParamJson,
                        oldParamJson
                   );
    }

    /**
     * @return
     * @exception
     * @author zzq
     * @date 2020/6/20 7:09 下午
     * <p>
     *     构建请求体
     * </p>
     */
    private <T> ProcessData buildProcessData (Object newParam, Object oldParam, OptTypeDef optTypeDef) throws  Exception{
        String oldParamJson = null;
        String newParamJson = null;
        String differenceField = "";
        //TODO 此处的方法等待其他人完成
        if (newParam instanceof Product ) {
            // 过滤 & 翻译
            Object newValidFiled = bpmProductProvider.filterValidFiled((Product) newParam);
            newParamJson =  bpmProductProvider.translate((BpmProduct) newValidFiled,optTypeDef);

            Object oldValidFiled = null;
            if(oldParam != null ) {
                oldValidFiled = bpmProductProvider.filterValidFiled((Product) oldParam);
                oldParamJson = bpmProductProvider.translate((BpmProduct) oldValidFiled,optTypeDef);
            }
            differenceField = bpmProductProvider.contrastDifference((BpmProduct)newValidFiled, (BpmProduct)oldValidFiled);
        }else if (newParam instanceof ProductGroup ){
            // 过滤 & 翻译
            Object newValidFiled = bpmProductGroupProvider.filterValidFiled((ProductGroup) newParam);
            newParamJson = bpmProductGroupProvider.translate((BpmProductGroup) newValidFiled,optTypeDef);

            Object oldValidFiled = null;
            if(oldParam != null ) {
                oldValidFiled = bpmProductGroupProvider.filterValidFiled((ProductGroup) oldParam);
                oldParamJson = bpmProductGroupProvider.translate((BpmProductGroup) oldValidFiled,optTypeDef);
            }
            differenceField = bpmProductGroupProvider.contrastDifference((BpmProductGroup)newValidFiled, (BpmProductGroup)oldValidFiled);
        }else if (newParam instanceof ProductSub ){
            // 过滤 & 翻译
            Object newValidFiled = bpmProductSubProvider.filterValidFiled((ProductSub) newParam);
            newParamJson = bpmProductSubProvider.translate((BpmProductSub) newValidFiled,optTypeDef);

            Object oldValidFiled = null;
            if(oldParam != null ) {
                 oldValidFiled = bpmProductSubProvider.filterValidFiled((ProductSub) oldParam);
                oldParamJson = bpmProductSubProvider.translate((BpmProductSub) oldValidFiled,optTypeDef);
            }
            differenceField =  bpmProductSubProvider.contrastDifference((BpmProductSub)newValidFiled, (BpmProductSub)oldValidFiled);
        }else {
            logger.error("未知类型的参数审批newParam[{}],oldParam[{}]",
                    KC.json.serializerNoType(newParam),
                    KC.json.serializerNoType(oldParam));
            throw new CjjClientException(422, "未知类型的参数审批!!!!!");
        }

        // 对比差异字段
        return  new ProcessData(
                optTypeDef,
                oldParam == null ? null: oldParamJson,
                newParam == null ? null: newParamJson,
                differenceField
        );
    }








    /**
     * @return
     * @param paramType  参数类型 ，产品、子产品、产品组
     * @exception
     * @author zzq
     * @date 2020/6/20 7:04 下午
     * <p>
     *     构建请求
     * </p>
     */
    private <T> ProcessDataReq buildProcessDataReq(ProcessData processData, OptTypeDef optTypeDef, String paramType) {
        ProcessDataReq processDataReq = new ProcessDataReq(
                deCode(KC.threadLocal.getUserName()) +
                        KC.date.format(new Date(),KC.date.YYYYMMDDHHMMSS) +
                        "发起的["+selectOptCn(optTypeDef)+"]"+paramType+"参数流程",
                createDesc(),
                optTypeDef == null? null : optTypeDef.toString(),
                calcDueDate()
        );
        logger.info("Call approval system, processData:[{}],ProcessDataReq:[{}]",processData,processDataReq);
        return processDataReq;
    }

    /**
     * @return
     * @exception
     * @author zzq
     * @date 2020/5/25 1:53 下午
     * <p>
     *     查看产品是否需要被审核
     * </p>
     * @param clazz
     */
    private Boolean checkParam(String clazz,OptTypeDef optTypeDef) {
        // 是否开启审批
        if (!bpmEnable) {
            return Boolean.FALSE;
        }
        // 产品组新增不用审批, 后需求变更，产品组新增也需要审批
//        if (ProductGroup.class.getCanonicalName().equals(clazz) && OptTypeDef.C.equals(optTypeDef)){
//            return Boolean.FALSE;
//        }
        return checkParams.contains(clazz);
    }

    /**
     * @return
     * @exception
     * @author zzq
     * @date 2020/5/25 1:45 下午
     * <p>
     *     根据操作枚举值，转换对应的中文描述
     * </p>
     */
    private String selectOptCn(OptTypeDef optTypeDef) {
        String options = null;
        if (OptTypeDef.D.equals(optTypeDef)) {
            options = "删除";
        }else if (OptTypeDef.C.equals(optTypeDef)){
            options = "新增";
        }else if (OptTypeDef.U.equals(optTypeDef)){
            options= "修改";
        }
        return options;
    }


    public <T> void deleteParameterObject(String key, Class<T> clazz) throws ProcessException {
        if (key == null) {
            key = GLOBAL_KEY;
        }
        unifiedParameterService.deleteParameter(clazz.getCanonicalName(), key);
    }


    private  String deCode(String str) {
        if (str ==null){
            return str ;
        }
        String[] split = str.split(",");
        byte[] b = new byte[split.length];
        for (int i =0;i<split.length;i++){
            b[i] = Byte.parseByte(split[i]);
        }
        return new String(b);
    }

    /**
     * @return
     * @exception
     * @author zzq
     * @date 2020/5/25 10:59 上午
     * <p>
     *     生成描述信息
     * </p>
     */
    private String createDesc() {
        return "Initiation process by productfactorymgr:"+KC.threadLocal.getUserId();
    }

    /**
     * <p>
     *   计算当前时间 + 过期时间
     * </p>
     */
    private Date calcDueDate(){
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.DATE, duedays);
        return cal.getTime() ;
    }


    /**
     * <p>
     * 根据paramClazz和key获取参数名
     * </p>
     *
     * @param paramClazz
     * @param key
     * @return
     */
    public String getParamName(String paramClazz, String key) {
        return unifiedParameterService.getParamName(paramClazz, key);
    }

    /**
     * <p>
     * 根据paramClazz获取参数key和参数名映射
     * </p>
     *
     * @param paramClazz
     * @return
     */
    public Map<String, String> getParamNameMapping(String paramClazz) {
        return unifiedParameterService.getParamNameMapping(paramClazz);
    }

    /**
     * <p>
     * 根据class类型和paramKey从起始位置精确匹配参数
     * </p>
     *
     * @param paramKey
     * @param paramClazz
     * @return
     */
    public <T extends Serializable> Map<String, T> startWithRetrieveParameter(String paramKey, Class<T> paramClazz) {
        return startWithRetrieveParameter(paramKey, paramClazz.getCanonicalName());
    }

    /**
     * <p>
     * 根据class类型和paramKey从起始位置精确匹配参数
     * </p>
     *
     * @param paramKey
     * @param paramClazz
     * @return
     */
    @SuppressWarnings("unchecked")
    public <T extends Serializable> Map<String, T> startWithRetrieveParameter(String paramKey, String paramClazz) {
        Map<String, UnifiedParameter> params = unifiedParameterService.startWithRetrieveParameters(paramKey, paramClazz,false);
        Map<String, T> result = new HashMap<String, T>();
        for (Entry<String, UnifiedParameter> entry : params.entrySet()) {
            String content = entry.getValue().getParameterXML();
            T object = (T) xstream.fromXML(content);
            result.put(entry.getKey(), object);
        }
        return result;
    }

    /**
     * <p>
     * 根据class类型匹配参数
     * </p>
     *
     * @param paramClazz
     * @return
     */
    public <T extends Serializable> Map<String, T> startWithRetrieveParameterAll(Class<T> paramClazz) {
        return startWithRetrieveParameterAll(paramClazz.getCanonicalName());
    }

    /**
     * <p>
     * 根据class类型匹配参数
     * </p>
     *
     * @param paramClazz
     * @return
     */
    @SuppressWarnings("unchecked")
    public <T extends Serializable> Map<String, T> startWithRetrieveParameterAll(String paramClazz) {
        Map<String, UnifiedParameter> params = unifiedParameterService.startWithRetrieveParametersAll(paramClazz);
        Map<String, T> result = new HashMap<String, T>();
        for (Entry<String, UnifiedParameter> entry : params.entrySet()) {
            String content = entry.getValue().getParameterXML();
            T object = (T) xstream.fromXML(content);
            result.put(entry.getKey(), object);
        }
        return result;
    }


    /**
     * @return
     * @exception
     * @author zzq
     * @date 2020/6/22 11:08 上午
     * <p>
     *      这里只用是否对同一条数据做多次修改操作就行了
     * </p>
     */
    private void  allowProcess(Object obj){
        ApprovalStatus approvalStatus = null;
        if (obj instanceof ProductGroup) {
            approvalStatus = ((ProductGroup) obj).getApprovalStatus();
        }else if (obj instanceof  Product) {
            approvalStatus = ((Product) obj).getApprovalStatus();
        }else if (obj instanceof ProductSub) {
            approvalStatus = ((ProductSub) obj).getApprovalStatus();
        }
        if (ApprovalStatus.I.equals(approvalStatus)) {
            throw new CjjClientException(422, "当前参数已经存在修改审批，请等待上一个审批结束再做修改");
        }
    }

    public Object decode(String data) {

        return xstream.fromXML(data);
    }

    public String encode(Object obj) {

        return xstream.toXML(obj);
    }


    public Boolean existName(String name) {
        return unifiedParameterService.existName(name);
    }
}
