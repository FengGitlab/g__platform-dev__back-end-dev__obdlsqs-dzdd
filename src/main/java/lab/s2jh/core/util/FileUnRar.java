package lab.s2jh.core.util;

import java.io.File;
import java.io.FileOutputStream;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import com.github.junrar.Archive;
import com.github.junrar.rarfile.FileHeader;

public class FileUnRar {
	
	 public static void unrar(File sourceRar,File destDir) throws Exception { 

	       Archive archive = null; 

	       FileOutputStream fos = null; 


	       try { 

	           archive = new Archive(sourceRar); 

	           FileHeader fh = archive.nextFileHeader(); 

	           //int count = 0; 

	           File destFileName = null; 

	           while (fh != null) { 
	               String compressFileName=""; 
	               // 判断文件路径是否有中文
	               if(existZH(fh.getFileNameW())){


	                compressFileName =fh.getFileNameW().trim(); 

	               }else{ 


	                compressFileName =fh.getFileNameString().trim();   

	               } 
	               String OS = System.getProperty("os.name").toLowerCase();
	                if (!(OS.indexOf("windows") > -1)) {
	                    compressFileName=  compressFileName.replaceAll("\\\\","/"); 
	                } 
	            
	               destFileName = new File(destDir.getAbsolutePath() + "/" +compressFileName); 
	               if (fh.isDirectory()) { 

	                    if (!destFileName.exists()){ 

	                       destFileName.mkdirs(); 

	                    } 

	                    fh =archive.nextFileHeader(); 

	                    continue; 

	               }  

	               if (!destFileName.getParentFile().exists()) { 

	                   destFileName.getParentFile().mkdirs(); 

	                } 

	               fos = new FileOutputStream(destFileName); 

	               archive.extractFile(fh, fos); 

	               fos.close(); 

	               fos = null; 

	               fh = archive.nextFileHeader(); 

	           } 

	 

	            archive.close(); 

	           archive = null; 


	        }catch (Exception e) { 

	           throw e; 

	        }finally { 

	           if (fos != null) { 

	               try { 

	                    fos.close(); 

	                    fos = null; 

	               } catch (Exception e) { 

	                    //ignore 

	               } 

	           } 

	           if (archive != null) { 

	               try { 

	                    archive.close();  

	                    archive = null; 

	               } catch (Exception e) { 

	                    //ignore 

	               } 

	           } 

	       } 

	    }

	    // 判断路径是否带中文

	    public static boolean existZH(String str) { 

	       String regEx = "[\\u4e00-\\u9fa5]"; 

	       Pattern p = Pattern.compile(regEx); 

	       Matcher m = p.matcher(str); 

	       while (m.find()) { 

	           return true; 

	       } 

	       return false; 

	    }


}
