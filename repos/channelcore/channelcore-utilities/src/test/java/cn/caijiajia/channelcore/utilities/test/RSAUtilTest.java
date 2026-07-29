package cn.caijiajia.channelcore.utilities.test;

import cn.caijiajia.channelcore.utilities.encrptor.rsa.RSAUtil;
import org.junit.Test;
import org.powermock.core.classloader.annotations.PowerMockIgnore;

@PowerMockIgnore("javax.crypto.*")
public class RSAUtilTest extends PowerMockBaseTest {

    @Test
    public void copyProperties() throws Exception {
        String result = RSAUtil.encrypt("test", "MIGfMA0GCSqGSIb3DQEBAQUAA4GNADCBiQKBgQCVsFqwRJHvuYhkWRWx+fu4n4W1mSMnooFquzTfZkGLbZ9SGVrvArg4Mx1mNzGbH/sYagOD5IXIv1o4b3FNe5yP3e/HL0zR8MfCb6gaKvBfARk99B1Zghs8B0nDqjoiMpSuMF2xa+QrMoPnCE9lMhMX5Ru4dNjEFgFqiw7FUh8eMwIDAQAB");
        System.out.println(result);
        result = RSAUtil.decrypt(result, "MIICdgIBADANBgkqhkiG9w0BAQEFAASCAmAwggJcAgEAAoGBAIFwtzeGrQmrElHJLV/+zXheSiuCyp1AskAkGmqZ2vnhGa7gE1cA6v20ZYiA6Pxi7d2X8VwDqwi3hCO35h+vG+cEz3rlNotM7zDDdoEdMtszu+tvAkHv+sbuK43Ggu+q7T/ZS1bhH3aYUc63VSU1z4YJTIBufX+ZWLrKm9lO1U9ZAgMBAAECgYBZjDwEevRc+u+6iv4MKj/FpR2UynAXqDlo7FEmLHh0ZIkbFUPr7eOkTtfrPptwd5Rtt/8vFA6QAj21ZDUc+EzJYwVIGGLf8C4jiiTORARk4KNrP+IYgCLlE9HQvGGu1SWGNJQsb78xG8rzm/Aia/wjTAeLOd8K5LS2ozVHWXPw/QJBALfzCu+PPmWDnVXng4o5R+ZAr6Tz8GWL4EQrs/JinuDNsrM+jArZ+xKAQLnEH2NwUpU6DRhTvI25+6I/kIU8OKcCQQC0I/EtobKISj8+sR7TlRfvcJAFFiuhPJF3xSMQ/GRsQZo/Yg1bbQH/EWmiXjhwzi2wAk5g/FUpwzbttOaTizf/AkEAsEAVeFfdx1KGTCsZpDUiKQJNyVVaP1H4vhjJwDKyXF97G7eQY01c/esZGWVLVfHnjsgih+6juYA8FMem56I9/QJAcyt3iqESr6gof0BmYQe1YdQpf9cI1fEPX++d18JFwiC/KT7bI1SyLg1H6BMtKpHnC9ytl7w8BpNUju1VbYdYqQJAUtzg/bgZmeWn5Jeg86b/IeEy3XprXg+so5oZTO+hKm+grQdDT4H7Yb6LqWYK8k2RRfS4lEqcTXeuwf5KQmCR+g==");
        System.out.println(result);

    }
}

