package py.gov.mitic.antsv.model.converter;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import py.gov.mitic.antsv.enums.ResultadoTestEnum;

@Converter(autoApply = true)
public class ResultadoTestConverter implements AttributeConverter<ResultadoTestEnum, String> {

    @Override
    public String convertToDatabaseColumn(ResultadoTestEnum atributo) {
        return atributo == null ? null : atributo.getValor();
    }

    @Override
    public ResultadoTestEnum convertToEntityAttribute(String valor) {
        return valor == null ? null : ResultadoTestEnum.desdeValor(valor);
    }
}