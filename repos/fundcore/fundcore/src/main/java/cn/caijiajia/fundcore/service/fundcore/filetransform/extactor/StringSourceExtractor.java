package cn.caijiajia.fundcore.service.fundcore.filetransform.extactor;

public class StringSourceExtractor implements SettableFileSourceExtractor {
    private String source;
    public StringSourceExtractor(String source){
        this.source=source;
    }

    public StringSourceExtractor(){

    }

    @Override
    public String extractor() {
        return source;
    }

    @Override
    public FileSourceExtractor setSource(String source) {
        return new StringSourceExtractor(source);
    }
}
