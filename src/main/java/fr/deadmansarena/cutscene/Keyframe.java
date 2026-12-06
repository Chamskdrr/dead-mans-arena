package fr.deadmansarena.cutscene;

/**
 * Un instant clé d'une cinématique : où est la caméra et à quelle hauteur est la torche à ce moment-là.
 * Entre deux instants clés, la {@link Timeline} calcule les valeurs intermédiaires.
 *
 * @param time       le moment, en secondes depuis le début de la cinématique
 * @param cameraX    le centre de la caméra dans le décor, en pixels
 * @param torchRaise la hauteur de la torche : 0 baissée, 1 levée, entre les deux pendant le geste
 */
public record Keyframe(float time, float cameraX, float torchRaise) {
}
