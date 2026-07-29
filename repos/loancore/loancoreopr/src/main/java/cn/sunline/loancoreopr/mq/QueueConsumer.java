package cn.sunline.loancoreopr.mq;

import cn.sunline.cls.param.bpm.entity.BpmProduct;
import cn.sunline.cls.param.bpm.entity.BpmProductGroup;
import cn.sunline.cls.param.bpm.entity.BpmProductSub;
import cn.sunline.cls.param.def.Product;
import cn.sunline.cls.param.def.ProductGroup;
import cn.sunline.cls.param.def.ProductSub;
import cn.sunline.cls.param.enums.ApprovalStatus;
import cn.sunline.cls.param.facility.BpmProcessFacility;
import cn.sunline.cls.param.infrastructure.model.bo.BClsBpmProcess;
import cn.sunline.cls.param.infrastructure.server.repos.RClsBpmProcess;
import cn.sunline.cls.param.infrastructure.server.repos.RClsBpmProcessHis;
import cn.sunline.cls.param.infrastructure.shared.enums.BpmProcessStatusDef;
import cn.sunline.cls.param.infrastructure.shared.enums.OptTypeDef;
import cn.sunline.cls.param.infrastructure.shared.model.ClsBpmProcess;
import cn.sunline.cls.param.infrastructure.shared.model.ClsBpmProcessHis;
import cn.sunline.cls.param.infrastructure.shared.model.QClsBpmProcess;
import cn.sunline.cls.param.service.ParameterConfplusPusher;
import cn.sunline.cls.param.surface.api.ParameterSurface;
import cn.sunline.common.KC;
import com.alibaba.fastjson.JSONObject;
import com.querydsl.jpa.impl.JPAQuery;
import com.thoughtworks.xstream.XStream;
import com.thoughtworks.xstream.io.xml.DomDriver;
import com.thoughtworks.xstream.mapper.MapperWrapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import scala.annotation.meta.param;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class QueueConsumer {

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



    @Autowired
    private ParameterConfplusPusher confPlusPusher;

    @Value("${confplus.flag:false} ")
    private Boolean confplusEnable;

    @PersistenceContext(unitName = "default")
    private EntityManager em;
    @Autowired
    BpmProcessFacility bpmProcessFacility;
    @Autowired
    private RClsBpmProcess rClsBpmProcess;
    private static Logger logger = LoggerFactory.getLogger(QueueConsumer.class);

    @Autowired
    private RClsBpmProcessHis rClsBpmProcessHis;

    @Autowired
    ParameterSurface parameterSurface;


    public void  receveProductMsg(@Payload Object message)throws  Exception {
        process(message,"product");
    }


    public void  receveProductSubMsg(@Payload Object message)throws  Exception {
        process(message,"productSub");
    }


    public void  receveProductGroupMsg(@Payload Object message)throws  Exception {
        process(message,"productGroup");
    }

    private void process (Object message,String processKey) throws  Exception {
        logger.info("接受到消息[{}]",message);
        if (message instanceof JSONObject) {
            JSONObject jsonObj = (JSONObject) message;
            String orderNo = jsonObj.getString("orderNo");
            String status = jsonObj.getString("status");
            Map<String,Object> optType = KC.json.reSerializerNoType(jsonObj.get("dataMap").toString(),Map.class);
            Object opType = optType.get("OPTTYPE");
            KC.threadLocal.setCurrentOrg("SHUHE");
            if (orderNo == null || status == null) {
                logger.error("消息异常");
                throw  new RuntimeException("消息异常");
            }
            this.completeProcess(orderNo, BpmProcessStatusDef.valueOf( status),processKey,opType.toString());
        } else {
            logger.warn("Unrecognized message!");
        }
    }



    /**
     * @param orderNo 订单号
     * @param bpmProcessStatus  审批结果状态
     * @param processKey  判断当前审批的是产品还是产品组还是子产品
     * @param optType 操作类型   U:修改、 C:新增
     * <p>
     * 		根据传过来的bpmProcessStatus将该流程切换为该状态，并移入历史表
     *
     * 	  审批失败，就把状态直接更新到pcm_prm_object 中
     * 	  审批成功，
     * 	            如果是新增直接修改状态，
     * 	            如果是修改需要把数据覆盖掉
     * </p>
     */
    @Transactional(rollbackFor = RuntimeException.class)
    public void completeProcess(String orderNo, BpmProcessStatusDef bpmProcessStatus,String processKey,String optType)throws  Exception {
        OptTypeDef optTypeDef = OptTypeDef.valueOf(optType);
        logger.info("processKey:[{}],orderNo:[{}],审批返回状态为[{}]",processKey,orderNo,bpmProcessStatus);
        ClsBpmProcess clsBpmProcess = queryProcessData(orderNo);
        String contentNew = clsBpmProcess.getContentNew();
        ApprovalStatus approvalStatus = BpmProcessStatusDef.STATUS_APPROVED.equals(bpmProcessStatus)? ApprovalStatus.S: ApprovalStatus.F;
        Map<String,Object> obj = KC.json.reSerializerNoType(contentNew, HashMap.class);
        // 如果审批失败
        if (ApprovalStatus.F.equals(approvalStatus)) {
            approvalFailedOrAddSuccess(processKey, approvalStatus, obj,optTypeDef);
        }else {
            // 审批通过
            // 判断当前操作是新增操作还是修改操作
            if (OptTypeDef.C.equals(optTypeDef)) {
                approvalFailedOrAddSuccess(processKey, approvalStatus, obj,optTypeDef);
            } else if (OptTypeDef.U.equals(optTypeDef)) {
                successfullyModified(processKey,contentNew);
            } else {
                logger.error("不能识别的审批类型[{}]",optTypeDef);
            }
        }

        generateLog(clsBpmProcess, bpmProcessStatus);
    }


    /**
     * @param processKey  流程处理标识
     * @param contentNew  修改后的参数
     * @return
     * @exception
     * @author zzq
     * @date 2020/7/5 11:47 上午
     * <p>
     *     修改审批通过
     * </p>
     */
    private void successfullyModified (String processKey,String contentNew) {
        String key = null;
        String paramClazz = null;
        String xml = null;
        if("product".equals(processKey)){
            Product product = KC.json.reSerializerNoType(contentNew, Product.class);
            product.setApprovalStatus(ApprovalStatus.S);
            product.setOrderNo(null);
            key = product.getProductCd();
            paramClazz = product.getClass().getCanonicalName();
            xml = xstream.toXML(product);
            parameterSurface.updateParameterObject(product.getProductCd(), product.getProductName(), product,false);
        } else if ("productGroup".equals(processKey)) {
            ProductGroup productGroup = KC.json.reSerializerNoType(contentNew, ProductGroup.class);
            productGroup.setApprovalStatus(ApprovalStatus.S);
            productGroup.setOrderNo(null);
            key = productGroup.getProductGroupCd();
            paramClazz = productGroup.getClass().getCanonicalName();
            xml = xstream.toXML(productGroup);
            parameterSurface.updateParameterObject(productGroup.getProductGroupCd(), productGroup.getProductGroupName(), productGroup,false);
        }else if ("productSub".equals(processKey)){
            ProductSub productSub = KC.json.reSerializerNoType(contentNew, ProductSub.class);
            productSub.setApprovalStatus(ApprovalStatus.S);
            productSub.setOrderNo(null);
            key = productSub.getProductSubCd();
            paramClazz = productSub.getClass().getCanonicalName();
            xml = xstream.toXML(productSub);
            parameterSurface.updateParameterObject(productSub.getProductSubCd(), productSub.getProductSubName(), productSub,false);
        }
        if(confplusEnable) {
            logger.info("修改成功，推送参数");
            confPlusPusher.mergeProductParam(key, paramClazz, xml);
        }
    }


    /**
     * @return
     * @exception
     * @author zzq
     * @date 2020/7/5 11:43 上午
     * <p>
     *     如果审批失败 或 新增产品、子产品、产品组的成功操作，调用此方法，更新pcm_prm_object 的状态
     * </p>
     */
    private void approvalFailedOrAddSuccess(String processKey,ApprovalStatus approvalStatus,Map<String,Object> obj,OptTypeDef optTypeDef) {
        String key = null;
        String paramClazz = null;
        String xml = null;
        if("product".equals(processKey)){
            String productCd = (String)obj.get("productCd");
            Product product = parameterSurface.getParameterObject(productCd, Product.class);
            product.setApprovalStatus(approvalStatus);
            key = product.getProductCd();
            paramClazz = product.getClass().getCanonicalName();
            xml = xstream.toXML(product);
            parameterSurface.updateParameterObject(productCd, product.getProductName(), product,false);
        } else if ("productGroup".equals(processKey)) {
            String productCd = (String)obj.get("productGroupCd");
            ProductGroup productGroup = parameterSurface.getParameterObject(productCd, ProductGroup.class);
            productGroup.setApprovalStatus(approvalStatus);
            key = productGroup.getProductGroupCd();
            paramClazz = productGroup.getClass().getCanonicalName();
            xml = xstream.toXML(productGroup);
            parameterSurface.updateParameterObject(productCd, productGroup.getProductGroupName(), productGroup,false);
        }else if ("productSub".equals(processKey)){
            String productCd = (String)obj.get("productSubCd");
            ProductSub product = parameterSurface.getParameterObject(productCd, ProductSub.class);
            product.setApprovalStatus(approvalStatus);
            key = product.getProductSubCd();
            paramClazz = product.getClass().getCanonicalName();
            xml = xstream.toXML(product);
            parameterSurface.updateParameterObject(productCd, product.getProductSubName(), product,false);
        }

        if (OptTypeDef.C.equals(optTypeDef) && ApprovalStatus.S.equals(approvalStatus)) {
            if(confplusEnable) {
                logger.info("新增成功，推送参数");
                confPlusPusher.mergeProductParam(key, paramClazz, xml);
            }
        }
    }

    /**
     *
     * @param orderNo :订单号
     * @return :流程key下面所有流程对象
     */
    public ClsBpmProcess queryProcessData(String orderNo) {
        QClsBpmProcess qKcBpmProcess = QClsBpmProcess.clsBpmProcess;
        JPAQuery<ClsBpmProcess> query = new JPAQuery<>(em);
        // 根据流程key和bpmProcessInstCd查询出当前流程的状态，然后回显给调用方
        query.select(qKcBpmProcess).from(qKcBpmProcess).where(
                qKcBpmProcess.bpmProcessInstCd.eq(orderNo));
        ClsBpmProcess clsBpmProcess = query.fetchOne();
        if (null == clsBpmProcess){
            logger.error("没有该流程key对应的实例!",orderNo);
            throw  new RuntimeException("没有该流程key对应的实例!");
        }
        return clsBpmProcess;
    }



    private void generateLog(ClsBpmProcess kc,BpmProcessStatusDef bpmProcessStatus) {
        logger.info("一个流程结束，生成日志在BClsBpmProcessHst");
        kc.setBpmProcessStatus(bpmProcessStatus);
        ClsBpmProcessHis kcBpmProcessHis = new ClsBpmProcessHis();
        BeanUtils.copyProperties(kc, kcBpmProcessHis);
        rClsBpmProcessHis.save(kcBpmProcessHis);
        rClsBpmProcess.deleteById(kc.getId());
    }

}
