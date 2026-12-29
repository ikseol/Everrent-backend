package com.everrent.items.item;

import com.everrent.items.Image.ItemImage;
import com.everrent.items.Image.ItemImageRepository;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;

@Service
@AllArgsConstructor
public class ItemService {

    private final ItemRepository itemRepository;
    private final ItemImageRepository itemImageRepository;

    // 물품 등록 API
    @Transactional // 잘못된 요청 롤백을 위해 사용
    public Item saveItem(ItemRequestDTO i, Long ownerId) {
        // 컨트롤러에서 요청DTO와 로그인세션의 소유자ID를 받아옴.
        // 받아온 정보(DTO, ID)를 item 객체로 변환
        Item savedItem = new Item(i, ownerId);
        // 변환한 item을 DB에 저장
        itemRepository.save(savedItem);
        // 저장한 객체를 다시 컨트롤러로 리턴
        return savedItem;
    }

    // 물품 상세 + 이미지 조회 API
    public ItemResponseDTO itemDetail(Long itemId) {
        // 컨트롤러에서 itemId만 받아옴.

        // 받아온 정보를 토대로 itemRepository에서 물건 상세 정보를 조회한 후 item 변수에 저장
        Item item = itemRepository.findById(itemId).orElseThrow(
                // orElseThrow를 활용해 없는 물품 조회 시 404와 오류 메시지 출력
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "물품을 찾을 수 없습니다")
        );
        // 받아온 정보를 토대로 itemImageRepository에서 물건 이미지 리스트를 조회한 후 itemImages에 저장.
        List<ItemImage> itemImages = itemImageRepository.findByItemIdOrderBySortOrderAsc(itemId);

        // DTO는 ItemImageUrl을 List<String>으로 받기 때문에 변환 과정이 필요함.
        // ItemImageUrl만 따로 추출해서 새로운 리스트에 저장.
        List<String> itemImageUrl = new ArrayList<>();
        for (ItemImage image: itemImages) {
            itemImageUrl.add(image.getImageUrl());
        }

        // 물건 상세 정보와 이미지URL을 responseDTO로 변환한 후 리턴
        return new ItemResponseDTO(item, itemImageUrl);
    }

    /*
    사용자 소유 물품 목록 조회
    */
    public List<ItemResponseDTO> myItems(Long ownerId) {
        List<Item> itemList = itemRepository.findByOwnerId(ownerId);

        // 만약 findByOwnerId로 조회한 리스트가 비어있다면
        if (itemList.isEmpty()) {
            // 예외 발생시켜서 404 반환
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "등록한 물품이 없습니다.");
        }

        // 사용자의 모든 물품+물품 이미지URL을 담기 위한 리스트 생성
        List<ItemResponseDTO> itemResponseDTOList = new ArrayList<>();

        for(Item i : itemList) {
            // 리스트를 순회하며 사용자 물건의 id를 조회
            Long itemId = i.getId();

            //조회한 물건의 id의 이미지를 리스트로 저장
            List<ItemImage> itemImages = itemImageRepository.findByItemIdOrderBySortOrderAsc(itemId);

            // DTO는 ItemImageUrl을 List<String>으로 받기 때문에 변환 과정이 필요함.
            // ItemImageUrl만 따로 추출해서 새로운 리스트에 저장.
            List<String> itemImageUrl = new ArrayList<>();
            for (ItemImage image: itemImages) {
                itemImageUrl.add(image.getImageUrl());
            }

            // for Each로 순회하는 item + 별도로 조회해서 저장한 이미지 url을 DTO로 만들고
            ItemResponseDTO myItem = new ItemResponseDTO(i, itemImageUrl);

            // 그 정보를 itemResponseDTOList에 저장
            itemResponseDTOList.add(myItem);
        }

        return itemResponseDTOList;
    }

    /*
    물품 정보 수정 API
    */
    @Transactional
    public ItemResponseDTO editItem(Long itemId, Long userId, ItemEditRequestDTO dto) {
        Item item = itemRepository.findById(itemId).orElseThrow(
                // 조회 결과가 없다면 404
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "잘못된 물품입니다.")
        );

        // userId와 ownerId가 같지않다면
        if (!userId.equals(item.getOwnerId())) {
            // 403
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "타인의 물품은 수정할 수 없습니다.");
        }

        // Transactional 어노테이션에 의해서 .save 없이 더티체킹만으로 수정 진행됨
        item.edit(dto);

        // 수정된 물품을 응답 dto로 변경해서 리턴
        return new ItemResponseDTO(item);
    }

    /*
    * 물품 삭제 API
    * */
    @Transactional
    public String deleteItem(Long itemId, Long userId) {
        Item item = itemRepository.findById(itemId).orElseThrow(
                // 조회 결과가 없다면 404
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "잘못된 물품입니다.")
        );

        // userId와 ownerId가 같지않다면
        if (!userId.equals(item.getOwnerId())) {
            // 403
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "타인의 물품은 삭제할 수 없습니다.");
        }

        itemImageRepository.deleteAllByItemId(itemId);
        itemRepository.deleteById(itemId);

        return item.getTitle() + " 물건이 정상 삭제 되었습니다.";
    }
}
