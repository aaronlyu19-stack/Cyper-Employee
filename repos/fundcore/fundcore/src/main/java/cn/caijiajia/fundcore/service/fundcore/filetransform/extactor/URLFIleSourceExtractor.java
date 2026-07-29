package cn.caijiajia.fundcore.service.fundcore.filetransform.extactor;

import cn.caijiajia.framework.exceptions.CjjClientException;
import org.springframework.core.io.DefaultResourceLoader;
import org.springframework.core.io.Resource;

import java.io.IOException;

public class URLFIleSourceExtractor implements SettableFileSourceExtractor {
    private static DefaultResourceLoader DEFAULTRESOURCELOADER=new DefaultResourceLoader();

    private Resource resource;

    @Override
    public Object extractor() {
        try {
            return resource.getInputStream();
        } catch (IOException e) {
            return null;
        }
    }

    @Override
    public FileSourceExtractor setSource(String source) {
        Resource resource = DEFAULTRESOURCELOADER.getResource(source);
        URLFIleSourceExtractor urlfIleSourceExtractor = new URLFIleSourceExtractor();
        urlfIleSourceExtractor.resource=resource;
        return urlfIleSourceExtractor;
    }
}
