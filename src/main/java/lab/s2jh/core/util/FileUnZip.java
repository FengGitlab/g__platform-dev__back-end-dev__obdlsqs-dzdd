package lab.s2jh.core.util;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.Enumeration;

import org.apache.commons.lang3.StringUtils;
import org.apache.tools.zip.ZipEntry;
import org.apache.tools.zip.ZipFile;
public class FileUnZip {
	
	
	/**
	 * 
	 * @param parent 文件目录
	 * @return  返回shp文件路径
	 */
	
	public static String getShpFile(String parent) {
		File flie=new File(parent);
		if(flie.getAbsolutePath().endsWith(".shp")) {
			return flie.getAbsolutePath();
		}
		if(flie.isDirectory()) {
			File[] children=flie.listFiles();
			for(File f:children) {
				String path=getShpFile(f.getAbsolutePath());
				if(StringUtils.isNotBlank(path)) {
					return path;
				}
				
			}
		}
		return null;
	}
	public static void delDir(File f) {
	    // 判断是否是一个目录, 不是的话跳过, 直接删除; 如果是一个目录, 先将其内容清空.
	    if(f.isDirectory()) {
	        // 获取子文件/目录
	        File[] subFiles = f.listFiles();
	        // 遍历该目录
	        for (File subFile : subFiles) {
	            // 递归调用删除该文件: 如果这是一个空目录或文件, 一次递归就可删除. 如果这是一个非空目录, 多次
	            // 递归清空其内容后再删除
	        	System.gc();  
	            delDir(subFile);
	        }
	    }
	    // 删除空目录或文件
	    f.delete();
	}
	 /**
     * 解压zip文件
     * 
     * @param sourceFile,待解压的zip文件;
     *            toFolder,解压后的存放路径
     * @throws Exception
     **/

    public static void zipToFile(File sourceFile, String toFolder) throws IOException {
        String toDisk = toFolder;// 接收解压后的存放路径
        ZipFile zfile = new ZipFile(sourceFile.getAbsolutePath(), "utf-8");// 连接待解压文件
        File disk=new File(toDisk);
        if(!disk.isDirectory()) {
        	disk.mkdirs();
        }
        Enumeration zList = zfile.getEntries();// 得到zip包里的所有元素
        ZipEntry ze = null;
        byte[] buf = new byte[1024];
        while (zList.hasMoreElements()) {
            ze = (ZipEntry) zList.nextElement();
            File outputfile=  new File(disk.getAbsolutePath()+"/"+ze.getName()); 
            if (ze.isDirectory()) {
            	outputfile .mkdirs();
                continue;
            }
            OutputStream outputStream = null;
            InputStream inputStream = null;
            try {
                // 以ZipEntry为参数得到一个InputStream，并写到OutputStream中
               outputStream = new BufferedOutputStream(
            	   new FileOutputStream(
            		   outputfile.getAbsolutePath()));
               inputStream = new BufferedInputStream(zfile.getInputStream(ze));
                int readLen = 0;
                while ((readLen = inputStream.read(buf, 0, 1024)) != -1) {
                    outputStream.write(buf, 0, readLen);
                }
                inputStream.close();
                outputStream.close();
            } catch (Exception e) {
                // log.info("解压失败："+e.toString());
            	e.printStackTrace();
               // throw new IOException("解压失败：" + e.toString());
            } finally {
                if (inputStream != null) {
                    try {
                        inputStream.close();
                    } catch (IOException ex) {

                    }
                }
                if (outputStream != null) {
                    try {
                        outputStream.close();
                    } catch (IOException ex) {
                        ex.printStackTrace();
                    }
                }
                inputStream = null;
                outputStream = null;
            }

        }
        zfile.close();
    }

    /**
     * 
     * 给定根目录，返回一个相对路径所对应的实际文件名.
     * 
     * @param zippath
     *            指定根目录
     * 
     * @param absFileName
     *            相对路径名，来自于ZipEntry中的name
     * 
     * @return java.io.File 实际的文件
     * 
     */

/*    private static File getRealFileName(String zippath, String absFileName) {
        // log.info("文件名："+absFileName);
    	System.err.println("absFileName:"+absFileName);
    	String str=File.separator;
    	if(str.equals("\\")) {
    		str="\\";
    	}
        String[] dirs = absFileName.split(str, absFileName.length());
        File ret = new File(zippath);// 创建文件对象
        if (dirs.length > 1) {
            for (int i = 0; i < dirs.length - 1; i++) {
                ret = new File(ret, dirs[i]);
            }
        }
        if (!ret.exists()) {// 检测文件是否存在
            ret.mkdirs();// 创建此抽象路径名指定的目录
        }
        ret = new File(ret, dirs[dirs.length - 1]);// 根据 ret 抽象路径名和 child
                                                    // 路径名字符串创建一个新 File 实例
        return ret;
    }*/
    

}
