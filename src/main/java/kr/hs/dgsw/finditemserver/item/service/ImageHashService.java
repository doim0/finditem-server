package kr.hs.dgsw.finditemserver.item.service;

import kr.hs.dgsw.finditemserver.common.BusinessException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.IOException;

@Service
public class ImageHashService {

    private static final int HASH_SIZE = 8;

    public String hash(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "이미지 파일은 필수입니다.");
        }

        try {
            BufferedImage original = ImageIO.read(file.getInputStream());
            if (original == null) {
                throw new BusinessException(HttpStatus.BAD_REQUEST, "지원하지 않는 이미지 형식입니다.");
            }

            BufferedImage resized = new BufferedImage(HASH_SIZE, HASH_SIZE, BufferedImage.TYPE_BYTE_GRAY);
            Graphics2D graphics = resized.createGraphics();
            graphics.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            graphics.drawImage(original, 0, 0, HASH_SIZE, HASH_SIZE, null);
            graphics.dispose();

            int[] pixels = new int[HASH_SIZE * HASH_SIZE];
            int total = 0;
            for (int y = 0; y < HASH_SIZE; y++) {
                for (int x = 0; x < HASH_SIZE; x++) {
                    int value = resized.getRaster().getSample(x, y, 0);
                    pixels[y * HASH_SIZE + x] = value;
                    total += value;
                }
            }

            int average = total / pixels.length;
            long hash = 0L;
            for (int pixel : pixels) {
                hash <<= 1;
                if (pixel >= average) {
                    hash |= 1L;
                }
            }
            return String.format("%016x", hash);
        } catch (IOException exception) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "이미지 파일을 읽을 수 없습니다.");
        }
    }

    public int distance(String leftHash, String rightHash) {
        if (leftHash == null || rightHash == null) {
            return Integer.MAX_VALUE;
        }
        long left = Long.parseUnsignedLong(leftHash, 16);
        long right = Long.parseUnsignedLong(rightHash, 16);
        return Long.bitCount(left ^ right);
    }
}
