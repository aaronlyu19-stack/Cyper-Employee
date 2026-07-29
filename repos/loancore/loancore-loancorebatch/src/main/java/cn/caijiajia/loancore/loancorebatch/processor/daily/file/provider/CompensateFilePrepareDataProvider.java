package cn.caijiajia.loancore.loancorebatch.processor.daily.file.provider;

import org.springframework.stereotype.Component;

/**
 * 代偿文件数据准备
 * @description: CompensateFilePrepareDataProvider
 * @author: zfl
 * @create: 2025-09-07 14:51
 **/
@Component
public class CompensateFilePrepareDataProvider  extends BaseFilePrepareDataProvider {

    @Override
    protected String getFetchDataSql() {
        return "select id,uid from loan_compensate_file where id>:minOffset and batch_no=:batchNo and handle_status in('INIT','FAIL') order by id limit :limitSize";
    }
}