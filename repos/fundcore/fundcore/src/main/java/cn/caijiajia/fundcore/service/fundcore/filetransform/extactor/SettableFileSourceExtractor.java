package cn.caijiajia.fundcore.service.fundcore.filetransform.extactor;

import cn.caijiajia.fundcore.service.fundcore.filetransform.exception.FileReTransParseException;

public interface SettableFileSourceExtractor extends FileSourceExtractor {

    FileSourceExtractor setSource(String source) throws FileReTransParseException;

}
