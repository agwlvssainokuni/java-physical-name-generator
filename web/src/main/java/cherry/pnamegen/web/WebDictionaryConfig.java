package cherry.pnamegen.web;

import cherry.pnamegen.core.PhysicalNameConverter;
import cherry.pnamegen.core.dictionary.DictionarySource;
import cherry.pnamegen.core.dictionary.DictionarySources;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * 起動時に{@code pnamegen.web.dictionary-files}の辞書ファイルを読み込み、
 * {@link PhysicalNameConverter}をSingleton Beanとして公開する(BR-web-1, BR-web-3)。
 * 辞書ファイルの形式が不正な場合、Bean生成に失敗しアプリケーションは起動しない(BR-web-2)。
 */
@Configuration
@EnableConfigurationProperties(WebProperties.class)
public class WebDictionaryConfig {

    @Bean
    public PhysicalNameConverter physicalNameConverter(WebProperties properties) {
        List<DictionarySource> sources = new ArrayList<>();
        for (String path : properties.dictionaryFiles()) {
            sources.add(DictionarySources.fromPath(Path.of(path)));
        }
        return new PhysicalNameConverter(sources);
    }
}
