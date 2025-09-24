package co.com.crediya.model.exception;

public class UsuarioExistenteException extends RuntimeException{
    public UsuarioExistenteException(String message){
        super(message);
    }
}
