package com.xhzb;


import org.junit.jupiter.api.Test;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.ExtractedTextFormatter;
import org.springframework.ai.reader.pdf.PagePdfDocumentReader;
import org.springframework.ai.reader.pdf.config.PdfDocumentReaderConfig;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;


import java.util.List;


@SpringBootTest
public class VectorTest {
    @Autowired
    private VectorStore vectorStore;
    @Autowired
    private TokenTextSplitter tokenTextSplitter;


    @Test
    public void testPdfReader() throws Exception {
        PagePdfDocumentReader pdfDocumentReader = new PagePdfDocumentReader("classpath:护理员工工作手册.pdf",
                PdfDocumentReaderConfig.builder()
                        .withPageTopMargin(0)
                        .withPageExtractedTextFormatter(ExtractedTextFormatter
                                .builder().withNumberOfTopTextLinesToDelete(0).build())
                        .build());

        List<Document> documents = pdfDocumentReader.read();
        //配置切割向量块 参数
        List<Document> documentList = tokenTextSplitter.apply(documents);
        // 向量数据库录入 chunks块
        vectorStore.add(documentList);
    }
    }
