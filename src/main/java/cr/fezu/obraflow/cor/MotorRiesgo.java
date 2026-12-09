package cr.fezu.obraflow.cor;
import org.springframework.stereotype.Component;
import java.nio.file.*;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.TimeUnit;
import java.util.regex.*;
import java.io.IOException;
@Component
public class MotorRiesgo {
    public String ejecutar(String modo,String entrada,int segundos){
        Path salida=null; Process p=null;
        try {
            String bin=System.getenv("OBRAFLOW_PYTHON");
            if(bin==null||bin.isBlank()){
                Path base=Path.of(System.getProperty("user.home"),"ObraFlow",".venv");
                Path exe=base.resolve(System.getProperty("os.name").toLowerCase().contains("win")?"Scripts/python.exe":"bin/python");
                bin=Files.isRegularFile(exe)?exe.toString():"python";
            }
            Path script=Path.of("python","riesgo.py").toAbsolutePath();
            if(!Files.isRegularFile(script))throw new IllegalArgumentException("No se encontró python/riesgo.py; ejecute desde la raíz del repositorio.");
            salida=Files.createTempFile("obraflow-ia-",".json");
            p=new ProcessBuilder(bin,script.toString(),modo).redirectError(ProcessBuilder.Redirect.DISCARD).redirectOutput(salida.toFile()).start();
            try(var stream=p.getOutputStream()){stream.write(entrada.getBytes(StandardCharsets.UTF_8));}
            if(!p.waitFor(segundos,TimeUnit.SECONDS)){p.destroyForcibly();throw new IllegalArgumentException("El motor IA excedió el tiempo permitido.");}
            if(p.exitValue()!=0||Files.size(salida)>1000000)throw new IllegalArgumentException("Motor IA no disponible. Revise Python y scikit-learn.");
            return Files.readString(salida,StandardCharsets.UTF_8).strip();
        }catch(IOException ex){throw new IllegalArgumentException("No se pudo ejecutar Python. Revise el entorno virtual.");}
        catch(InterruptedException ex){Thread.currentThread().interrupt();throw new IllegalArgumentException("Operación IA interrumpida.");}
        finally{if(p!=null&&p.isAlive())p.destroyForcibly();if(salida!=null)try{Files.deleteIfExists(salida);}catch(IOException ignored){}}
    }
    static double numero(String json,String key){Matcher m=Pattern.compile("\""+key+"\"\\s*:\\s*(-?[0-9]+(?:\\.[0-9]+)?)").matcher(json);if(!m.find())throw new IllegalArgumentException("Respuesta IA inválida.");return Double.parseDouble(m.group(1));}
    static String texto(String json,String key){Matcher m=Pattern.compile("\""+key+"\"\\s*:\\s*\"([^\"\\\\]*)\"").matcher(json);if(!m.find())throw new IllegalArgumentException("Respuesta IA inválida.");return m.group(1);}
}
