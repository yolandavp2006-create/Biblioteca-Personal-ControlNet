package XML;

import com.fasterxml.jackson.dataformat.xml.XmlMapper;
import POJOs.*;

import java.io.File;

public class LeerXML {
    public static GestorLibros cargar() throws Exception {
        XmlMapper mapper = new XmlMapper();
        return mapper.readValue(new File("libros.xml"), GestorLibros.class);
    }
}