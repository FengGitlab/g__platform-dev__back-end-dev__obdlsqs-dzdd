package lab.s2jh.core.util;

import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.zip.GZIPInputStream;

import org.apache.tools.tar.TarEntry;
import org.apache.tools.tar.TarInputStream;
import org.springframework.web.multipart.MultipartFile;

public class UnTargzUtil {
	
	/** 
     * 构建目录 
     * @param outputDir 
     * @param subDir 
     */  
    public static void createDirectory(String outputDir,String subDir){     
        File file = new File(outputDir);  
        if(!(subDir == null || subDir.trim().equals(""))){//子目录不为空  
            file = new File(outputDir + "/" + subDir);  
        }  
        if(!file.exists()){  
              if(!file.getParentFile().exists())
                  file.getParentFile().mkdirs();
            file.mkdirs();  
        }  
    }
	 /** 
     * 解压tar.gz 文件 
     * @param file 要解压的tar.gz文件对象 
     * @param outputDir 要解压到某个指定的目录下 
     * @throws IOException 
     */  
    public static void unTarGz(FileInputStream inputStream,String outputDir) throws IOException{
        TarInputStream tarIn = null;  
        try{  
            tarIn=new TarInputStream(new GZIPInputStream(new BufferedInputStream(inputStream)), 1024*2);
              
            createDirectory(outputDir,null);//创建输出目录  

            TarEntry entry = null;  
            while( (entry = tarIn.getNextEntry()) != null ){  
                  
                if(entry.isDirectory()){//是目录
                    createDirectory(outputDir,entry.getName());//创建空目录  
                }else{//是文件
                    File tmpFile = new File(outputDir + "/" + entry.getName());
                  
                    createDirectory(tmpFile.getParent(),null);//创建输出目录  
                    OutputStream out = null;  
                    try{  
                        out = new FileOutputStream(tmpFile);
                        int length = 0;
                          
                        byte[] b = new byte[2048];
                          
                        while((length = tarIn.read(b)) != -1){
                            out.write(b, 0, length);
                        }
                      
                    }catch(IOException ex){
                        throw ex;  
                    }finally{
                    	if(out!=null)
                    		out.close();  
                    }  
                }
            }  
        }catch(IOException ex){
            throw new IOException("解压归档文件出现异常",ex);
        } finally{  
            try{  
                if(tarIn != null){  
                    tarIn.close();  
                }  
            }catch(IOException ex){  
                throw new IOException("关闭tarFile出现异常",ex);  
            }  
        }  
    }
    
    public boolean isValidxml(String src){
    	if(src==null){
    		return false;
    	}
    	 Pattern pattern = Pattern.compile("^((?!hede|c).)*$");
    	 Matcher matcher = pattern.matcher(src);
    	return 	 matcher.matches();
    }

}
