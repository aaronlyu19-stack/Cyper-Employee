package cn.sunline.cls.own.service.tnm.datafix;

import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.cls.infrastructure.shared.model.ClsOrder;
import cn.sunline.cls.infrastructure.shared.model.QClsOrder;
import cn.sunline.cls.own.service.api.tnm.proto.*;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;
import cn.sunline.yer.dictionary.enums.RespCode;
import com.querydsl.jpa.impl.JPAQueryFactory;
import org.apache.commons.collections4.CollectionUtils;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @program: cls-parent
 * @description:
 * @author: moruihai
 * @create: 2023-05-06 19:10
 **/
public class AutoFillClsOrderCheckFilter extends AbstractProcessFilter<ClsTxnContext<AutoFillClsOrderReq, AutoFillClsOrderResp>> {
    @PersistenceContext(unitName = "default")
    private EntityManager em;

    QClsOrder qClsOrder = QClsOrder.clsOrder;
    @Override
    public ExecuteStatus process(ClsTxnContext<AutoFillClsOrderReq, AutoFillClsOrderResp> context) {
        AutoFillClsOrderReq req = context.getReqInfo();
        AutoFillClsOrderResp resp = context.getRespInfo();
        if(CollectionUtils.isEmpty(req.getClsOrders())){
            resp.setRespCode(RespCode.E_001.name());
            resp.setRespDesc("数据为空");
            return ExecuteStatus.STOP;
        }
        List<ClsOrderBo> clsOrderBos = req.getClsOrders();
        if(req.getClsOrders().stream().anyMatch(item ->item.getId() == null)){
            resp.setRespCode(RespCode.E_001.name());
            resp.setRespDesc("存在id为空数据");
            return ExecuteStatus.STOP;
        }
        List<Long> ids = req.getClsOrders().stream().map(ClsOrderBo::getId).collect(Collectors.toList());

        List<ClsOrder> existClsOrders = new JPAQueryFactory(em).selectFrom(qClsOrder).where(qClsOrder.id.in(ids)).fetch();
        if(CollectionUtils.isNotEmpty(existClsOrders)){
            List<Long> existIds = existClsOrders.stream().map(ClsOrder::getId).collect(Collectors.toList());
            clsOrderBos = clsOrderBos.stream().filter(item -> !existIds.contains(item.getId())).collect(Collectors.toList());
        }

        if(CollectionUtils.isEmpty(clsOrderBos)){
            resp.setRespCode(RespCode.E_001.name());
            resp.setRespDesc("数据全部已存在");
            return ExecuteStatus.STOP;
        }

        context.setClsOrderBos(clsOrderBos);
        return ExecuteStatus.CONTINUE;
    }
}
