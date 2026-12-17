package com.campuspulse.service;

import com.campuspulse.exception.BusinessException;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.security.SecureRandom;
import java.util.HexFormat;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

/** Saves uploaded event pictures in the "uploads" folder. */
@Service
public class FileStorageService {

	private static final long MAX_BYTES = 2 * 1024 * 1024; // 2 MB

	private final Path uploadDir;
	private final SecureRandom random = new SecureRandom();

	public FileStorageService(@Value("${app.upload-dir:uploads}") String uploadDir) {
		this.uploadDir = Paths.get(uploadDir).toAbsolutePath().normalize();
	}

	public Path getUploadDir() {
		return uploadDir;
	}

	/** Returns the saved file name, or null when no file was chosen. */
	public String saveImage(MultipartFile file) {
		if (file == null || file.isEmpty()) {
			return null;
		}
		if (file.getSize() > MAX_BYTES) {
			throw new BusinessException("Image must be 2 MB or smaller.");
		}
		try {
			String extension = detectImageType(file);
			if (extension == null) {
				throw new BusinessException("Image must be a JPG, PNG or WebP file.");
			}
			Files.createDirectories(uploadDir);
			byte[] name = new byte[8];
			random.nextBytes(name);
			String fileName = "ev_" + HexFormat.of().formatHex(name) + "." + extension;
			try (InputStream in = file.getInputStream()) {
				Files.copy(in, uploadDir.resolve(fileName), StandardCopyOption.REPLACE_EXISTING);
			}
			return fileName;
		} catch (IOException ex) {
			throw new BusinessException("Could not save the uploaded image.");
		}
	}

	public void delete(String fileName) {
		if (fileName == null || fileName.isBlank()) {
			return;
		}
		try {
			Path target = uploadDir.resolve(fileName).normalize();
			if (target.startsWith(uploadDir)) {
				Files.deleteIfExists(target);
			}
		} catch (IOException ignored) {
			// not important if an old picture cannot be removed
		}
	}

	/** Looks at the first bytes of the file (not the name) to know the real type. */
	private String detectImageType(MultipartFile file) throws IOException {
		byte[] head = new byte[12];
		int read;
		try (InputStream in = file.getInputStream()) {
			read = in.readNBytes(head, 0, head.length);
		}
		if (read >= 3 && (head[0] & 0xFF) == 0xFF && (head[1] & 0xFF) == 0xD8 && (head[2] & 0xFF) == 0xFF) {
			return "jpg";
		}
		if (read >= 8 && (head[0] & 0xFF) == 0x89 && head[1] == 'P' && head[2] == 'N' && head[3] == 'G') {
			return "png";
		}
		if (read >= 12 && head[0] == 'R' && head[1] == 'I' && head[2] == 'F' && head[3] == 'F'
				&& head[8] == 'W' && head[9] == 'E' && head[10] == 'B' && head[11] == 'P') {
			return "webp";
		}
		return null;
	}
}
