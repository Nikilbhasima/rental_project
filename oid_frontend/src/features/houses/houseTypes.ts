export interface House {
  id: number;
  name: string;
  address: string;
  flatCount:number;
  roomCount:number;
  rentedRoomCourt:number
}

export interface CreateHouse {
  name: string;
  address: string;
}

export interface AddFlat{
  id:number;
  name: string;
}

export interface Flat{
  id:number;
  name:string;
  roomCount:number;
  rentedRoomCount:number;
}