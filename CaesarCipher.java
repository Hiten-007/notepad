public class CaesarCipher {
	public static String encrypt(String text){
		int key = 3;
		StringBuilder cipherText = new StringBuilder();
		for(int i = 0; i < text.length(); i++){
			char ch = (char)((text.charAt(i) + key) % 128); 
			cipherText.append(ch);
		}
		return cipherText.toString();
	}

	public static String decrypt(String text) {
		int key = 3;
		StringBuilder plainText = new StringBuilder();
		for (int i = 0; i < text.length(); i++) {
			char ch = text.charAt(i);
			ch = (char) ((ch - key + 128) % 128);
			plainText.append(ch);
		}
		return plainText.toString();
	}
}