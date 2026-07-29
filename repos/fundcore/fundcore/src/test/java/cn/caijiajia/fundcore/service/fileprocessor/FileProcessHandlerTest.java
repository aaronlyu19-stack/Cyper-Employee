package cn.caijiajia.fundcore.service.fileprocessor;

import cn.caijiajia.fundcore.BaseTest;
import cn.caijiajia.fundcore.bo.fileprocessor.FileProcessBo;
import cn.caijiajia.fundcore.enums.fileprocessor.FileProcessorTypeEnum;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.loanutil.enums.BankEnum;
import org.junit.Ignore;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;

@Ignore
public class FileProcessHandlerTest extends BaseTest {

    @Autowired
    private FileProcessHandler fileProcessHandler;

    @Test
    public void testHand() {

        FileProcessBo fileProcessBo = new FileProcessBo();
        fileProcessBo.setBank(BankEnum.HTBANK.name());
        fileProcessBo.setFileDate("20230824-20230830");
        fileProcessBo.setFileType(FileProcessorTypeEnum.GUA_LEND);
//        fileProcessBo.setReset(true);
        DbKeyThreadlocalStore.setBankThreadLocal(fileProcessBo.getBank());
        fileProcessHandler.hand(fileProcessBo);
    }
}
