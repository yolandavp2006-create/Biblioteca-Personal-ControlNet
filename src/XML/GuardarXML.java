package XML;
import java.io.File;
import POJOs.*;
import com.fasterxml.jackson.dataformat.xml.XmlMapper;

public class GuardarXML {
        public static void guardar(GestorLibros gestor) throws Exception {
            XmlMapper mapper = new XmlMapper();
            mapper.writerWithDefaultPrettyPrinter()
                    .writeValue(new File("libros.xml"), gestor);
        }
}
