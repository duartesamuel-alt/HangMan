package co.edu.univalle.poe.mvc.model;

// Estados posibles al leer o guardar archivos
public enum Estado {
    GUARDADO_OK,
    GUARDADO_ERROR,
    CARGADO_OK,
    CARGADO_ERROR,
    ARCHIVO_VACIO,
    ARCHIVO_NO_EXISTE
}
