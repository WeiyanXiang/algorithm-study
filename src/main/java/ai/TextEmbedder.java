package ai;

/**
 * Turns text into a fixed-length vector, so that similar texts get vectors pointing in a similar direction.
 * <p>
 * {@link TfIdfEmbedder} is a simple version based on shared words. A real application would plug in a trained embedding
 * model here, which also matches different words with the same meaning.
 */
public interface TextEmbedder {
    double[] embed(String text);
}
