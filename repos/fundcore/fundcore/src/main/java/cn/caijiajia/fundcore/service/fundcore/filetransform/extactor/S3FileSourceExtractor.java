package cn.caijiajia.fundcore.service.fundcore.filetransform.extactor;

import java.io.InputStream;

public interface S3FileSourceExtractor extends SettableFileSourceExtractor {
    @Override
    InputStream extractor();

    @Override
    S3FileSourceExtractor setSource(String source);
}
