package cn.caijiajia.fundcore.service.fundcore.filetransform.extactor;

public interface FileSourceExtractor {
     String JSON_SERVICE="json";
     String S3_SERVICE="s3";
     String STRING_SERVICE="string";
     Object extractor();

}
