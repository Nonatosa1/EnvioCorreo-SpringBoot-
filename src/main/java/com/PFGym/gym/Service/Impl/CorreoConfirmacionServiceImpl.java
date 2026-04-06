package com.PFGym.gym.Service.Impl;

import com.PFGym.gym.dto.DatosCorreoConfirmacion;
import com.PFGym.gym.Exception.*;
import com.PFGym.gym.Service.*;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@Service
@RequiredArgsConstructor
public class CorreoConfirmacionServiceImpl implements CorreoConfirmacionService {

    private final JavaMailSender javaMailSender;

    @Value("${app.mail.from}")
    private String mailFrom;

    @Value("${app.confirmation.base-url}")
    private String confirmationBaseUrl;

    @Override
    public void enviarCorreoConfirmacion(DatosCorreoConfirmacion datos) {
        try {
            String linkConfirmacion = construirLinkConfirmacion(datos.getToken());

            MimeMessage mimeMessage = javaMailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, "UTF-8");

            helper.setFrom(mailFrom);
            helper.setTo(datos.getDestinatario());
            helper.setSubject("Confirma tu cuenta en el gimnasio");
            helper.setText(construirPlantillaHtml(datos.getNombreCompleto(), linkConfirmacion), true);

            javaMailSender.send(mimeMessage);

        } catch (MessagingException | MailException ex) {
            throw new EmailDispatchException("No fue posible enviar el correo de confirmación.", ex);
        }
    }

    private String construirLinkConfirmacion(String token) {
        return confirmationBaseUrl + "?token=" +
                URLEncoder.encode(token, StandardCharsets.UTF_8);
    }

    private String construirPlantillaHtml(String nombreCompleto, String linkConfirmacion) {
        return """
                <!DOCTYPE html>
                <html lang="es">
                <head>
                    <meta charset="UTF-8">
                    <title>Confirmación de cuenta</title>
                </head>
                <body style="margin:0; padding:0; background-color:#f4f6f8; font-family:Arial, sans-serif;">
                    <div style="max-width:600px; margin:40px auto; background:#ffffff; border-radius:12px; overflow:hidden; box-shadow:0 4px 14px rgba(0,0,0,0.08);">
                        
                        <div style="background:#111827; color:#ffffff; padding:24px; text-align:center;">
                            <h1 style="margin:0; font-size:24px;">Sistema del Gimnasio</h1>
                        </div>

                        <div style="padding:32px;">
                            <h2 style="margin-top:0; color:#111827;">Hola, %s</h2>
                            
                            <p style="font-size:16px; color:#374151; line-height:1.6;">
                                Tu cuenta fue registrada correctamente en el sistema del gimnasio.
                            </p>

                            <p style="font-size:16px; color:#374151; line-height:1.6;">
                                Para confirmar tu cuenta, da clic en el siguiente botón:
                            </p>

                            <div style="text-align:center; margin:32px 0;">
                                <a href="%s"
                                   style="background:#2563eb; color:#ffffff; text-decoration:none; padding:14px 28px; border-radius:8px; display:inline-block; font-weight:bold;">
                                    Confirmar cuenta
                                </a>
                            </div>

                            <p style="font-size:14px; color:#6b7280; line-height:1.6;">
                                Este enlace expirará en 24 horas.
                            </p>

                            <p style="font-size:14px; color:#6b7280; line-height:1.6;">
                                Si tú no solicitaste este registro, puedes ignorar este mensaje.
                            </p>
                        </div>

                        <div style="background:#f9fafb; padding:18px; text-align:center; color:#6b7280; font-size:12px;">
                            Gimnasio - Sistema administrativo
                        </div>
                    </div>
                </body>
                </html>
                """.formatted(nombreCompleto, linkConfirmacion);
    }
}
