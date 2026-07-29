package cn.sunline.cls.own.batch.daily.s6000;

import org.springframework.batch.item.ItemProcessor;
import org.springframework.stereotype.Component;

import cn.sunline.batch.task.reader.file.struct.LineItem;
import cn.sunline.cls.base.facility.context.LoanInfo;
import cn.sunline.common.KC;

/**
 * 机构号初始化
 */
@Component
public class P6002OrgInit implements ItemProcessor<LineItem<LoanInfo>, LineItem<LoanInfo>> {

	@Override
	public LineItem<LoanInfo> process(LineItem<LoanInfo> line) throws Exception {
		KC.threadLocal.setCurrentOrg(line.getLineObject().getLoan().getOrg());
		return line;
	}
}
