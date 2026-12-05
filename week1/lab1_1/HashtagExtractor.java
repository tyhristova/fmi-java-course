package week1.lab1_1;

public class HashtagExtractor {
    public static String[] extractHashtags(String post) {
        if(post.isEmpty()) {
            return new String[0];
        }

        String[] res = new String[post.length()];
        int index = 0;

        for (int i = 0; i < post.length(); i++) {
            if(post.charAt(i) == '#') {
                i++;
                StringBuilder word = new StringBuilder();

                while (i < post.length() && Character.isLetterOrDigit(post.charAt(i))) {
                    word.append(post.charAt(i));
                    i++;
                }

                if(!word.isEmpty()) {
                    boolean exists = false;
                    String target = word.toString().toLowerCase();

                    for(int j = 0; j < index; j++) {
                        if(res[j].equals(target)) {
                            exists = true;
                            break;
                        }
                    }

                    if(!exists){
                        res[index++] = target;
                    }
                }

                i--;
            }
        }

        String[] result = new String[index];

        for (int i = 0; i < index; i++) {
            result[i] = res[i];
        }

        return result;
    }

    public static void main(String[] args) {
        String[] tags = extractHashtags("#Java #Python");

        for (String tag : tags) {
            System.out.println(tag);
        }
    }
}