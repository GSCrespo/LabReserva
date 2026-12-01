package br.edu.ifsp.labreserva.listener;

import br.edu.ifsp.labreserva.web.UsuarioSessao;

import jakarta.servlet.http.HttpSessionListener;
import jakarta.servlet.http.HttpSessionEvent;
import jakarta.servlet.http.HttpSessionAttributeListener;
import jakarta.servlet.http.HttpSessionBindingEvent;

import java.util.concurrent.atomic.AtomicInteger;

public class SessaoListener implements HttpSessionListener,
        HttpSessionAttributeListener {

    private static final AtomicInteger usuariosOnline =
            new AtomicInteger(0);

    @Override
    public void sessionCreated(HttpSessionEvent evento) {

        System.out.println("[SESSAO] Sessao criada.");
    }

    @Override
    public void sessionDestroyed(HttpSessionEvent evento) {

        System.out.println("[SESSAO] Sessao encerrada.");
    }

    @Override
    public void attributeAdded(HttpSessionBindingEvent evento) {

        if (UsuarioSessao.ATRIBUTO.equals(evento.getName())) {

            usuariosOnline.incrementAndGet();

            System.out.println("[SESSAO] Usuarios online: "
                    + usuariosOnline.get());
        }
    }

    @Override
    public void attributeRemoved(HttpSessionBindingEvent evento) {

        if (UsuarioSessao.ATRIBUTO.equals(evento.getName())) {

            usuariosOnline.decrementAndGet();

            System.out.println("[SESSAO] Usuarios online: "
                    + usuariosOnline.get());
        }
    }

    public static int getUsuariosOnline() {

        return usuariosOnline.get();
    }
}