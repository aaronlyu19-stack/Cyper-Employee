package cn.sunline.loancoreopr.confplus;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import cn.sunline.cls.param.def.UnifiedParameter;
import cn.sunline.cls.param.enums.ApprovalStatus;
import cn.sunline.common.KC;
import com.thoughtworks.xstream.XStream;
import com.thoughtworks.xstream.io.xml.DomDriver;
import com.thoughtworks.xstream.mapper.MapperWrapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.querydsl.jpa.impl.JPAQueryFactory;

import cn.sunline.cls.param.infrastructure.shared.model.PcmPrmObject;
import cn.sunline.cls.param.infrastructure.shared.model.QPcmPrmObject;
import cn.sunline.cls.param.service.ParameterConfplusPusher;

/**
 * @author zzq
 * @date 2020/5/13
 *  全量导出
 */
@Service
public class FullExportService {

    Logger logger = LoggerFactory.getLogger(this.getClass());

    @Value("#{'${caijiajia.bpm.checkParams}'.split(',')}")
    private  List<String> checkParams;

    public static final String APPROVAL_STATUS  ="approvalStatus";

    private Long count ;

    private Long offset  = 0L;
    /**
     每次查询的行数
     */
    @Value("${caijiajia.pcm.fullexport.line.size}")
    private String lineSize = "1000";

//    @Autowired
//    IConfplusPushProcessor paramConfplusProcessor;
    
    @Autowired
    private ParameterConfplusPusher confplusPusher;


    QPcmPrmObject qPrmObject = QPcmPrmObject.pcmPrmObject;

    @PersistenceContext(unitName = "default")
    private EntityManager em;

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
     * @return
     * @exception
     * @author zzq
     * @date 2020/4/29 3:36 下午
     * <p>
     *      向confplus 推送数据
     * </p>
     */
    private void process() {
        List<PcmPrmObject> list  = new JPAQueryFactory(em)
                .select(qPrmObject)
                .from(qPrmObject)
                .orderBy(qPrmObject.id.asc())
                .offset(offset)
                .limit(Long.valueOf(lineSize))
                .fetch();
        list = list.stream()
                .filter(item -> !checkParams.contains(item.getParamClass()) ? true : paramEffect(item.getParamObject()))
                .collect(Collectors.toList());
        Set<String> clazzs = new HashSet<>();
        for (PcmPrmObject pcmPrmObject : list) {
        	if(!clazzs.contains(pcmPrmObject.getParamClass())) {
        		confplusPusher.pushAllConfByCLass(pcmPrmObject.getParamClass());
        		clazzs.add(pcmPrmObject.getParamClass());
        	}
        }
    }

    /**
     * @return
     * @exception
     * @author zzq
     * @date 2020/7/5 12:11 下午
     * <p>
     *     给定一个参数，判断是否生效
     * </p>
     */
    private Boolean paramEffect(String xml) {
        Object o = xstream.fromXML(xml);
        String s = KC.json.serializerNoType(o);
        Map map = KC.json.reSerializerNoType(s, Map.class);
        String str = (String)map.get(APPROVAL_STATUS);
        if (str != null) {
            ApprovalStatus approvalStatus = ApprovalStatus.valueOf(str);
            if (ApprovalStatus.I.equals(approvalStatus) || ApprovalStatus.F.equals(approvalStatus)) {
                return false;
            }
        }
        return true;
    }

    /**
     * @return
     * @exception
     * @author zzq
     * @date 2020/4/29 3:31 下午
     * <p>
     *      获取查询数据库的次数
     * </p>
     */
    private Long getTimes(){
        Long num = count/Long.valueOf(lineSize);
        return count%Long.valueOf(lineSize) == 0? num : num+1;
    }

    /**
     * @return
     * @exception
     * @author zzq
     * @date 2020/4/29 3:35 下午
     * <p>
     *      获取参数表中的总条数
     * </p>
     */
    private  void fetchCount(){
        this.count = new JPAQueryFactory(em).select(qPrmObject.count()).from(qPrmObject).fetchCount();
        logger.info("》》》》》》查询pcm_object共[{}]条数据",this.count);
    }

    public void run() {
        try {
            logger.info("》》》》》》》》》》》》向数禾科技confplus 全量导出参数 开始《《《《《《《《《《《《《《《");
            fetchCount();
            Long times = getTimes();
            logger.info("》》》》》》需要查询pcm_object共[{}]次", times);
            for (long i = 0; i < times; i++) {
                process();
                offset += Long.valueOf(lineSize);
            }
            logger.info("》》》》》》》》》》》》向数禾科技confplus 全量导出参数 结束《《《《《《《《《《《《《《《");
        } catch (Exception e) {
            logger.error("参数导出失败", e);
        }
    }
}
