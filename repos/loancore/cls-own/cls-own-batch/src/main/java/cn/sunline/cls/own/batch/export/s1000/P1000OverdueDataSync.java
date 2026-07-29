package cn.sunline.cls.own.batch.export.s1000;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.item.ItemProcessor;

import cn.sunline.batch.task.reader.file.struct.LineItem;

/**
 * 首次推送：
 * 客户信息   联系人   地址   工作   票据   车   房
 * <p>
 * 增量推送：
 * 借据   期供   各项余额   流水(首次逾期时推所有,之后只推增量)
 * <p>
 * collectBegDate 入催日期
 * collectEndDate 出催日期
 * collectCnt 入催次数
 * <p>
 * 入催当天：collectBegDate赋值 collectEndDate清空 collectCnt++
 * 出催当天：collectBegDate不变 collectEndDate赋值
 * <p>
 * step：
 * R：	入催between (上个批量日,批量日期) && (出催空 || 出催between (上个批量日,批量日期))
 * P：	1. 入催非空 出催空 Cnt为1		：首次入催	全量推数据
 * 2. 入催非空 出催空 Cnt不为1		：二次入催	增量推数据
 * 3. 入催非空 出催非空			：出催		增量推数据
 *
 * @author chenpengyu 13526652680
 * 2017年6月7日 上午10:06:07
 */
public class P1000OverdueDataSync implements ItemProcessor<LineItem<I1000OverDueInfo>, I1000OverDueInfo> {
	private Logger logger = LoggerFactory.getLogger(getClass());

	@PersistenceContext(unitName = "default")
	private EntityManager em;

	@Override
	public I1000OverDueInfo process(LineItem<I1000OverDueInfo> line) throws Exception {
		I1000OverDueInfo info = line.getLineObject();
		logger.info("催收卸数文件,借据号:[{}],入催日期:[{}],出催日期:[{}]", info.getLoan().getBillNo(), info.getLoan().getCollectBegDate(), info.getLoan().getCollectEndDate());
		return info;
	}

}
