/*
 * This file is part of qKnow.
 *
 * Copyright (c) 2025-present Jiangsu Qiantong Technology Co., Ltd.
 *
 * Use, reproduction, modification, and distribution of this file are
 * subject to the terms of the LICENSE file in the project root directory.
 *
 * For both commercial and non-commercial use, you must comply with the
 * requirements in LICENSE to retain the qKnow logo, copyright notices,
 * license notices, and attribution information. Any removal, concealment,
 * obscuring, replacement, or modification of such marks or notices requires
 * a separate commercial license obtained in advance from
 * Jiangsu Qiantong Technology Co., Ltd.
 *
 * When reproducing, modifying, or distributing this file or derivative
 * source code, you must retain this file header notice in its entirety.
 *
 * This notice is a summary of the license terms. The LICENSE file governs
 * the specific rights and obligations.
 *
 * Commercial licensing inquiries: https://docs.qknow.tech/business/policy.html
 */

package tech.qiantong.qknow.common.utils;

import com.itextpdf.text.Document;
import com.itextpdf.text.DocumentException;
import com.itextpdf.text.Font;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.pdf.BaseFont;
import com.itextpdf.text.pdf.PdfWriter;

import java.io.*;

/**
 * @author 鑸掓湀閼�
 * @date 2023/10/27 15:20
 **/
public class TxtConverUtil {
    /**
     * txt文本转为pdf并返回baes64编码
     */
    public static File txtToPdf(FileInputStream txtFilePath,String uploadFilePath) {
        File f = new File("");
        try {
            String FONT = "/home/qtt/src/Nami/fonts/";
            f = File.createTempFile("linshi", ".pdf", new File(uploadFilePath));
            String pdfFilePath = f.getAbsolutePath();
            // Convert txt to pdf
            Document document = new Document();
            OutputStream os = new FileOutputStream(pdfFilePath);
            PdfWriter.getInstance(document, os);
            //方法一：使用Windows系统字体(TrueType)
            BaseFont baseFont = BaseFont.createFont(FONT, BaseFont.IDENTITY_H, BaseFont.NOT_EMBEDDED);
            Font font = new Font(baseFont);
            InputStreamReader isr = new InputStreamReader(txtFilePath, "UTF-8");

            BufferedReader bufferedReader = new BufferedReader(isr);
            String str = "初始化";
            Boolean isDocument = false;
            if (bufferedReader.readLine() != null){
                document.open();
            }
            System.out.println(bufferedReader.readLine());
            while ((str = bufferedReader.readLine()) != null) {
                isDocument = true;
                document.add(new Paragraph(str, font));
            }
            if (isDocument) {
                document.close();
            }
        } catch (DocumentException | IOException e) {
            e.printStackTrace();
        }
        return f;
    }

    /**
     * 文件转为字节数组
     */
    private static byte[] readBytesFromFile (String filePath) throws IOException {
        File file = new File(filePath);
        InputStream inputStream = new FileInputStream(file);
        long fileSize = file.length();
        byte[] bytes = new byte[(int) fileSize];
        inputStream.read(bytes);
        inputStream.close();
        return bytes;
    }
}
