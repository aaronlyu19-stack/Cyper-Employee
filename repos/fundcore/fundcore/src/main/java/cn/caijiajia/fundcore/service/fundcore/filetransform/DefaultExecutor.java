package cn.caijiajia.fundcore.service.fundcore.filetransform;

import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.bo.filetransform.FileReTransBo;
import cn.caijiajia.fundcore.service.fundcore.filetransform.executor.FileTransExecutor;
import cn.caijiajia.fundcore.service.fundcore.filetransform.extactor.FileSourceExtractor;
import cn.caijiajia.fundcore.service.fundcore.filetransform.notifier.FileParserExceptionNotifier;
import cn.caijiajia.fundcore.service.fundcore.filetransform.notifier.FileResultNotifier;
import cn.caijiajia.fundcore.service.fundcore.filetransform.parser.FileReTransParser;
import lombok.Setter;

//这个类不是并发的如果需要防止并发看具体类型
public class DefaultExecutor implements Executor {
    private FileReTransParser fileReTransParser;
    private FileReTransBo fileTransferBo;

    private FileResultNotifier fileResultNotifier;
    private FileTransExecutor fileTransExecutor;
    private FileSourceExtractor fileSourceExtractor;

    private volatile boolean initStatus = false;

    @Setter
    private Boolean cacheResult = false;

    private volatile Object cacheObject;

    public DefaultExecutor(FileReTransParser fileReTransParser, FileReTransBo fileReTransBo) {
        this.fileReTransParser = fileReTransParser;
        this.fileTransferBo = fileReTransBo;
    }

    @Override
    public Object exec() {
        if(cacheResult&&cacheObject!=null){
            return cacheObject;
        }
        cacheObject=null;
        if(!initStatus){
            synchronized(this){
                init();
            }
        }
        if(fileResultNotifier instanceof FileParserExceptionNotifier){
            return fileResultNotifier.notice(null);
        }
        //否则进行解析
        Object notice;
        try{
             notice = fileResultNotifier.notice(fileTransExecutor.exec(fileSourceExtractor.extractor()));
        }catch (Exception e){
            return new FileParserExceptionNotifier(e).notice(null);
        }
        if(cacheResult){
            cacheObject=notice;
        }
        return notice;
    }

    private void init() {
        initExtractor();
        initExecutor();
        initNotifier();
        initStatus=true;
    }

    private void initExtractor() {
        try {
            fileSourceExtractor = fileReTransParser.parserExtractor(fileTransferBo);
            if(fileSourceExtractor==null){
                fileSourceExtractor=()->null;
            }
        } catch (Exception e) {
            fileSourceExtractor = () -> null;
            fileTransExecutor = e1 -> null;
            fileResultNotifier = new FileParserExceptionNotifier(e);
        }
    }

    private void initExecutor() {
        try {
            if (fileTransExecutor == null) {
                fileTransExecutor = fileReTransParser.parserExecutor(fileTransferBo);
                if(fileTransExecutor==null){
                    fileTransExecutor=e1->null;
                }
            }
        } catch (Exception e) {
            fileTransExecutor = e1 -> null;
            fileResultNotifier = new FileParserExceptionNotifier(e);
        }
    }

    private void initNotifier() {
        try {
            if (fileResultNotifier == null) {
                fileResultNotifier = fileReTransParser.parserNotifier(fileTransferBo);
                if(fileResultNotifier==null){
                    fileResultNotifier=e1->{
                        if(e1.getExecStatus()){
                            return e1.getResult();
                        }else {
                            throw new CjjServerException(1001,"执行错误 原因"+e1.getDescribe());
                        }
                    };
                }
                if (fileResultNotifier instanceof FileParserExceptionNotifier) {
                    throw new CjjServerException(1001, "代码编写异常" + fileReTransParser.getClass().getSimpleName() + "parserNotifier 返回FileParserExceptionNotifier");
                }
            }
        } catch (Exception e) {
            fileResultNotifier = new FileParserExceptionNotifier(e);
        }
    }
}
