package com.rari.scanner;
import android.graphics.BitmapFactory;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.zip.*;

final class WordExport {
 static final String W="http://schemas.openxmlformats.org/wordprocessingml/2006/main",R="http://schemas.openxmlformats.org/officeDocument/2006/relationships",WP="http://schemas.openxmlformats.org/drawingml/2006/wordprocessingDrawing",A="http://schemas.openxmlformats.org/drawingml/2006/main",PIC="http://schemas.openxmlformats.org/drawingml/2006/picture",REL="http://schemas.openxmlformats.org/package/2006/relationships";
 static final String XML="<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>";
 static void entry(ZipOutputStream z,String path,String text)throws IOException{z.putNextEntry(new ZipEntry(path));z.write((XML+text).getBytes(StandardCharsets.UTF_8));z.closeEntry();}
 static void make(File[] pages,File out)throws IOException{
  if(pages.length==0)throw new IOException("No pages");File tmp=new File(out.getParentFile(),"word.tmp");
  try(ZipOutputStream z=new ZipOutputStream(new FileOutputStream(tmp))){
   entry(z,"[Content_Types].xml","<Types xmlns=\"http://schemas.openxmlformats.org/package/2006/content-types\"><Default Extension=\"rels\" ContentType=\"application/vnd.openxmlformats-package.relationships+xml\"/><Default Extension=\"xml\" ContentType=\"application/xml\"/><Default Extension=\"jpg\" ContentType=\"image/jpeg\"/><Override PartName=\"/word/document.xml\" ContentType=\"application/vnd.openxmlformats-officedocument.wordprocessingml.document.main+xml\"/></Types>");
   entry(z,"_rels/.rels","<Relationships xmlns=\""+REL+"\"><Relationship Id=\"rId1\" Type=\""+R+"/officeDocument\" Target=\"word/document.xml\"/></Relationships>");
   StringBuilder doc=new StringBuilder("<w:document xmlns:w=\""+W+"\" xmlns:r=\""+R+"\" xmlns:wp=\""+WP+"\" xmlns:a=\""+A+"\" xmlns:pic=\""+PIC+"\"><w:body>");StringBuilder rel=new StringBuilder("<Relationships xmlns=\""+REL+"\">");
   for(int i=0;i<pages.length;i++){int id=i+1;String file="page"+id+".jpg";z.putNextEntry(new ZipEntry("word/media/"+file));try(InputStream in=new FileInputStream(pages[i])){MainActivity.copy(in,z);}z.closeEntry();rel.append("<Relationship Id=\"rId"+id+"\" Type=\""+R+"/image\" Target=\"media/"+file+"\"/>");BitmapFactory.Options o=new BitmapFactory.Options();o.inJustDecodeBounds=true;BitmapFactory.decodeFile(pages[i].getPath(),o);if(o.outWidth<=0||o.outHeight<=0)throw new IOException("Invalid image");double scale=Math.min(6500000.0/o.outWidth,8800000.0/o.outHeight);long cx=Math.round(o.outWidth*scale),cy=Math.round(o.outHeight*scale);
   if(i>0)doc.append("<w:p><w:pPr><w:spacing w:after=\"0\"/></w:pPr><w:r><w:br w:type=\"page\"/></w:r></w:p>");
   doc.append("<w:p><w:pPr><w:jc w:val=\"center\"/><w:spacing w:after=\"0\"/></w:pPr><w:r><w:drawing><wp:inline distT=\"0\" distB=\"0\" distL=\"0\" distR=\"0\"><wp:extent cx=\""+cx+"\" cy=\""+cy+"\"/><wp:docPr id=\""+id+"\" name=\"Page "+id+"\"/><a:graphic><a:graphicData uri=\""+PIC+"\"><pic:pic><pic:nvPicPr><pic:cNvPr id=\""+id+"\" name=\""+file+"\"/><pic:cNvPicPr/></pic:nvPicPr><pic:blipFill><a:blip r:embed=\"rId"+id+"\"/><a:stretch><a:fillRect/></a:stretch></pic:blipFill><pic:spPr><a:xfrm><a:off x=\"0\" y=\"0\"/><a:ext cx=\""+cx+"\" cy=\""+cy+"\"/></a:xfrm><a:prstGeom prst=\"rect\"><a:avLst/></a:prstGeom></pic:spPr></pic:pic></a:graphicData></a:graphic></wp:inline></w:drawing></w:r></w:p>");}
   doc.append("<w:sectPr><w:pgSz w:w=\"11906\" w:h=\"16838\"/><w:pgMar w:top=\"720\" w:right=\"720\" w:bottom=\"720\" w:left=\"720\" w:header=\"0\" w:footer=\"0\" w:gutter=\"0\"/></w:sectPr></w:body></w:document>");rel.append("</Relationships>");entry(z,"word/document.xml",doc.toString());entry(z,"word/_rels/document.xml.rels",rel.toString());
  }catch(IOException|RuntimeException e){tmp.delete();throw e;}
  if(!tmp.renameTo(out)){if(out.exists()&&!out.delete())throw new IOException("Cannot replace Word file");if(!tmp.renameTo(out))throw new IOException("Cannot finalize Word file");}
 }
}