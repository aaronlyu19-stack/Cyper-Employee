package cn.caijiajia.loancore.loancorebatch.processor.daily.file.provider;

import org.springframework.stereotype.Component;

/**
 * 放款文件数据准备
 *
 * @author wangzhicheng
 **/
@Component
public class LendFilePrepareDataProvider extends BaseFilePrepareDataProvider{

    @Override
    protected String getFetchDataSql() {
        return "select id,uid from loan_lend_file where id>:minOffset and batch_no=:batchNo and handle_status in('INIT','FAIL') order by id asc limit :limitSize";
    }
}
